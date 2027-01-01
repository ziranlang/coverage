import { wait, type Case } from "../case.ts";
import { looks, screen, textCases } from "./texts.ts";

/* What the same phone answers in stock React Native and here. index.js runs these cases
 * there and phone.tsx runs them here; phone.py compares both. The second start of each
 * app runs from right to left. */

const modals = [
  [false, false],
  [true, false],
  [true, true],
  [false, true]
];
const modalNames = ["ModalProps", "ModalPropsAndroid"].flatMap((name) => [
  `${name}.statusBarTranslucent`,
  `${name}.navigationBarTranslucent`
]);

const typed = "several words that need more than one line in a field of this width";
const fields: Record<string, any> = {
  "no picture": {},
  "a picture": { inlineImageLeft: "ic_probe" },
  "a picture and room": { inlineImageLeft: "ic_probe", inlineImagePadding: 21 },
  "a picture by another name": { inlineImageLeft: "IC-Probe", inlineImagePadding: 9 },
  "an unknown picture": { inlineImageLeft: "no_such_picture", inlineImagePadding: 21 }
};
const fieldNames = ["TextInputProps", "TextInputAndroidProps"].flatMap((name) => [
  `${name}.inlineImageLeft`,
  `${name}.inlineImagePadding`
]);

/* How high a field is that has no height of its own. */
const grown: Record<string, any> = {
  plain: {},
  large: { style: { fontSize: 23 } },
  "without padding": { style: { padding: 0, fontSize: 17 } },
  "with a line height": { style: { padding: 0, fontSize: 17, lineHeight: 31 } },
  "of more lines": { multiline: true, defaultValue: typed, style: { fontSize: 16 } },
  "of more high lines": {
    multiline: true,
    defaultValue: typed,
    style: { padding: 0, fontSize: 15, lineHeight: 24 }
  },
  "of three lines": { multiline: true, numberOfLines: 3, style: { padding: 0 } }
};
const grownNames = ["multiline", "numberOfLines", "style"].map(
  (name) => `TextInputProps.${name}`
);

const absolute = { position: "absolute", width: 30, height: 10 };
const plain = { width: 30, height: 10 };
/* The style of a view 200 wide, and of the views in it. */
const sides: Record<string, [any, any[]]> = {
  left: [{}, [{ ...absolute, left: 11 }]],
  right: [{}, [{ ...absolute, right: 11 }]],
  start: [{}, [{ ...absolute, start: 11 }]],
  end: [{}, [{ ...absolute, end: 11 }]],
  insetInlineStart: [{}, [{ ...absolute, insetInlineStart: 11 }]],
  marginLeft: [{}, [{ ...plain, marginLeft: 11 }]],
  marginRight: [{}, [{ ...plain, marginRight: 11 }]],
  marginStart: [{}, [{ ...plain, marginStart: 11 }]],
  marginEnd: [{}, [{ ...plain, marginEnd: 11 }]],
  paddingLeft: [{ paddingLeft: 11 }, [plain]],
  paddingRight: [{ paddingRight: 11 }, [plain]],
  paddingStart: [{ paddingStart: 11 }, [plain]],
  borderLeftWidth: [{ borderLeftWidth: 11 }, [plain]],
  borderRightWidth: [{ borderRightWidth: 11 }, [plain]],
  borderStartWidth: [{ borderStartWidth: 11 }, [plain]],
  row: [{ flexDirection: "row" }, [plain, { ...plain, marginLeft: 7 }]],
  "row-reverse": [{ flexDirection: "row-reverse" }, [plain, plain]],
  "flex-start": [{}, [{ ...plain, alignSelf: "flex-start" }]],
  "flex-end": [{}, [{ ...plain, alignSelf: "flex-end" }]],
  ltr: [{ direction: "ltr" }, [{ ...plain, marginLeft: 11 }]]
};
const aligns = ["auto", "left", "right", "center", "justify"];
const scripts = { latin: "some words", hebrew: "שלום עולם" };

/** The view of all cases and the cases, which wait until the view is there. */
export const stockCases = (React: any, native: any) => {
  const { createElement: create, useEffect, useState } = React;
  const { Appearance, I18nManager, Modal, Text, TextInput, View } = native;
  const way = I18nManager.isRTL ? "right to left" : "left to right";
  const texts = screen(create, native);
  const told: Record<string, any> = {};
  const has = async (...names: string[]) => {
    for (let i = 0; i < 100 && !names.every((name) => name in told); i++) {
      await wait(100);
    }
    return names.map((name) => told[name]);
  };
  const box = ({ nativeEvent }: any) => {
    const { x, y, width, height } = nativeEvent.layout;
    return [x, y, width, height];
  };

  const Fields = () =>
    create(
      View,
      { style: { position: "absolute", left: 0, top: 0 } },
      Object.keys(fields).map((name) =>
        create(TextInput, {
          key: name,
          ...fields[name],
          multiline: true,
          defaultValue: typed,
          style: { width: 150, height: 200, padding: 0, paddingLeft: 6, fontSize: 16 },
          onContentSizeChange: ({ nativeEvent }: any) => {
            const { width, height } = nativeEvent.contentSize;
            told[`field ${name}`] = [width, height];
          }
        })
      )
    );

  const Grown = () =>
    create(
      View,
      { style: { position: "absolute", left: 160, top: 0 } },
      Object.keys(grown).map((name) =>
        create(TextInput, {
          key: name,
          defaultValue: "words",
          ...grown[name],
          style: [{ width: 150 }, grown[name].style],
          onLayout: (event: any) => (told[`grown ${name}`] = box(event).slice(2))
        })
      )
    );

  const Sides = () =>
    create(
      View,
      { style: { position: "absolute", left: 0, top: 0, width: 200 } },
      Object.keys(sides).map((name) =>
        create(
          View,
          { key: name, style: { width: 200, height: 20, ...sides[name][0] } },
          sides[name][1].map((style, i) =>
            create(View, {
              key: i,
              collapsable: false,
              style,
              onLayout: (event: any) => (told[`${name} ${i}`] = box(event))
            })
          )
        )
      ),
      Object.entries(scripts).flatMap(([script, words]) =>
        aligns.map((textAlign) =>
          create(
            Text,
            {
              key: script + textAlign,
              style: { width: 200, textAlign, fontSize: 16 },
              onTextLayout: ({ nativeEvent }: any) =>
                (told[`${script} ${textAlign}`] = Math.round(nativeEvent.lines[0].x))
            },
            words
          )
        )
      )
    );

  const Windows = () => {
    const [at, turn] = useState(-1);
    useEffect(() => {
      const later = setTimeout(() => turn(at + 1), 1500);
      return () => clearTimeout(later);
    }, [at]);
    const root = (event: any) => {
      const size = box(event).slice(2).join(" ");
      told.window = [...new Set([...(told.window ?? []), size])];
    };
    const [status, navigation] = modals[at] ?? [];
    const name = `modal ${status} ${navigation}`;
    if (at === modals.length) {
      told.modals = true;
    }
    return create(
      View,
      { style: { flex: 1 }, onLayout: root },
      modals[at] &&
        create(
          Modal,
          {
            key: at,
            visible: true,
            statusBarTranslucent: status,
            navigationBarTranslucent: navigation,
            onRequestClose: () => {}
          },
          create(View, {
            style: { flex: 1, backgroundColor: "#2060c0" },
            onLayout: (event: any) => (told[name] = box(event).slice(2))
          })
        )
    );
  };

  const Screen = () =>
    create(
      View,
      { style: { flex: 1 } },
      create(Windows),
      I18nManager.isRTL ? null : texts.view,
      create(Fields),
      create(Grown),
      create(Sides)
    );

  const scheme = async () => {
    const seen = [Appearance.getColorScheme()];
    for (const next of ["dark", "light", "unspecified"]) {
      Appearance.setColorScheme(next);
      await wait(400);
      seen.push(Appearance.getColorScheme());
    }
    return seen;
  };

  const cases: Case[] = [
    ...modals.map(([status, navigation]) => ({
      id: `Android Modal under bars: ${status} ${navigation}`,
      covers: modalNames,
      run: async () => {
        await has("modals");
        return told[`modal ${status} ${navigation}`];
      }
    })),
    {
      id: "Android Modal leaves the app's window as it is",
      covers: modalNames,
      run: async () => {
        await has("modals");
        return told.window;
      }
    },
    ...Object.keys(fields).map((name) => ({
      id: `Android TextInput with ${name}`,
      covers: fieldNames,
      run: async () => (await has(`field ${name}`))[0]
    })),
    ...Object.keys(grown).map((name) => ({
      id: `Android TextInput ${name}`,
      covers: grownNames,
      run: async () => (await has(`grown ${name}`))[0]
    })),
    ...Object.entries(sides).map(([name, [, inner]]) => ({
      id: `Android ${way}: ${name}`,
      covers: ["I18nManager"],
      run: () => has(...inner.map((_, i) => `${name} ${i}`))
    })),
    ...Object.keys(scripts).map((script) => ({
      id: `Android ${way}: ${script} text`,
      covers: ["I18nManager", "TextStyle.textAlign"],
      run: () => has(...aligns.map((align) => `${script} ${align}`))
    })),
    ...(I18nManager.isRTL
      ? []
      : [
          ...textCases(texts.told),
          { id: "Android color scheme", covers: ["Appearance"], run: scheme }
        ])
  ];
  return { Screen, cases, count: Object.keys(looks).length };
};
