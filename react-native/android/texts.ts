import { wait, type Case } from "../case.ts";

/* Texts that the same phone lays out in stock React Native and here. At 160 dots per
 * inch a unit is a pixel, so that the answers of both are the same numbers. */

const words = "The quick brown fox jumps over the lazy dog near the riverbank";
const long =
  "Internationalization and misunderstandings characterize " +
  "extraordinary telecommunications responsibilities";
const uneven = "We can not know whether a considerably longer word follows this one";

type Look = {
  text?: any;
  style?: any;
  width?: number;
  props?: any;
  /** Styled texts in the text. */
  inner?: any[];
  covers: string[];
};

const style = (covers: string[], text: string, ...looks: any[]): any =>
  Object.fromEntries(
    looks.map((look) => [JSON.stringify(look), { covers, text, style: look }])
  );

const named = (name: string, covers: string[], look: any): any => ({
  [name]: { ...look, covers }
});

const padding = ["TextStyle", "TextStyle.includeFontPadding"];
const hyphens = [
  "TextProps.android_hyphenationFrequency",
  "unstable_NativeTextProps.android_hyphenationFrequency"
];
const strategies = [
  "TextProps.textBreakStrategy",
  "unstable_NativeTextProps.textBreakStrategy"
];

const marks = ["TextProps", "unstable_NativeTextProps"].flatMap((name) => [
  `${name}.ellipsizeMode`,
  `${name}.numberOfLines`
]);

export const looks: Record<string, Look> = {
  ...style(
    padding,
    words,
    ...[11, 14, 20, 33].flatMap((fontSize) =>
      [true, false].map((includeFontPadding) => ({ fontSize, includeFontPadding }))
    ),
    ...[10, 17, 24, 30.5].flatMap((lineHeight) =>
      [true, false].map((includeFontPadding) => ({ lineHeight, includeFontPadding }))
    ),
    { fontSize: 14.5 },
    { fontSize: 15.2, lineHeight: 21.3 }
  ),
  ...style(
    ["TextStyle.fontFamily"],
    words,
    ...[
      "serif",
      "monospace",
      "sans-serif",
      "sans-serif-light",
      "sans-serif-condensed",
      "sans-serif-medium",
      "cursive",
      "casual",
      "Roboto",
      "No such font"
    ].map((fontFamily) => ({ fontFamily, fontSize: 17 })),
    { fontFamily: "serif", fontWeight: "bold", fontStyle: "italic" },
    { fontFamily: "Vazirmatn", fontSize: 18 }
  ),
  ...style(
    ["TextStyle.fontWeight"],
    words,
    ...["100", "300", "500", "600", "700", "900", "bold"].map((fontWeight) => ({
      fontWeight,
      fontSize: 19
    }))
  ),
  ...style(["TextStyle.fontStyle"], words, { fontStyle: "italic", fontSize: 19 }),
  ...style(
    ["TextStyle.fontVariant"],
    "Waltz 1110 figs 0123456789",
    ...[
      ["small-caps"],
      ["tabular-nums"],
      ["proportional-nums"],
      ["oldstyle-nums", "proportional-nums"],
      ["lining-nums"],
      ["no-common-ligatures"],
      ["stylistic-one", "stylistic-four"]
    ].map((fontVariant) => ({ fontVariant, fontSize: 21 }))
  ),
  ...style(
    ["TextStyle.fontVariationSettings"],
    words,
    ...["'wght' 100", "'wght' 650", "'wght' 900", { wght: 250 }].map(
      (fontVariationSettings) => ({
        fontFamily: "Vazirmatn",
        fontSize: 18,
        fontVariationSettings
      })
    )
  ),
  ...style(
    ["TextStyle.letterSpacing"],
    words,
    { letterSpacing: 0.7 },
    { letterSpacing: -0.4, fontSize: 18 }
  ),
  ...Object.fromEntries(
    ["simple", "highQuality", "balanced"].flatMap((textBreakStrategy) =>
      [uneven, words, long].flatMap((text, i) =>
        [120, 157].map((width) => [
          `${textBreakStrategy} ${i} ${width}`,
          { text, width, props: { textBreakStrategy }, covers: strategies }
        ])
      )
    )
  ),
  ...Object.fromEntries(
    ["none", "normal", "full"].flatMap((android_hyphenationFrequency) =>
      [uneven, long].flatMap((text, i) =>
        [90, 133].map((width) => [
          `hyphens ${android_hyphenationFrequency} ${i} ${width}`,
          { text, width, props: { android_hyphenationFrequency }, covers: hyphens }
        ])
      )
    )
  ),
  ...named("hyphens in a right text", hyphens, {
    text: long,
    width: 110,
    style: { textAlign: "right", fontSize: 16 },
    props: { android_hyphenationFrequency: "full" }
  }),
  ...named("sizes in a line", padding, {
    text: "small ",
    width: 130,
    inner: [
      ["and large ", { fontSize: 29 }],
      ["then middle and more ", { fontSize: 20, fontWeight: "bold" }],
      ["tiny words", { fontSize: 9 }]
    ]
  }),
  ...named("sizes in lines of one height", padding, {
    text: "small ",
    width: 130,
    style: { lineHeight: 27 },
    inner: [
      ["and large ", { fontSize: 24 }],
      ["tiny words that follow it", { fontSize: 9 }]
    ]
  }),
  ...named("breaks and empty lines", padding, { text: "one\n\ntwo\nthree" }),
  ...named("other scripts", padding, {
    text: "Latin العربية 日本語 हिन्दी ไทย",
    width: 110
  }),
  ...Object.fromEntries(
    ["head", "middle", "tail", "clip", undefined].flatMap((ellipsizeMode) =>
      [1, 2].flatMap((numberOfLines) =>
        [words, "one\n\ntwo\nthree", "short"].map((text, i) => [
          `${numberOfLines} lines, ${ellipsizeMode} ${i}`,
          { text, props: { numberOfLines, ellipsizeMode }, covers: marks }
        ])
      )
    )
  )
};

/** The answers of one native module for every look, by its name. */
export const screen = (create: any, native: any) => {
  const { Text, View } = native;
  const told: Record<string, any> = {};
  const keep = (name: string, key: string, value: any) => {
    told[name] = { ...told[name], [key]: value };
  };
  const view = create(
    View,
    { style: { position: "absolute", left: 0, top: 0, width: 300 } },
    Object.keys(looks).map((name) => {
      const look = looks[name];
      return create(
        View,
        { key: name, style: { width: look.width ?? 160, alignItems: "flex-start" } },
        create(
          Text,
          {
            ...look.props,
            style: look.style,
            onLayout: ({ nativeEvent }: any) => {
              const { width, height } = nativeEvent.layout;
              keep(name, "size", [width, height]);
            },
            onTextLayout: ({ nativeEvent }: any) =>
              keep(
                name,
                "lines",
                nativeEvent.lines.map((line: any) => [
                  line.text,
                  line.y,
                  line.height,
                  line.ascender,
                  line.descender,
                  Math.round(line.capHeight * 100),
                  Math.round(line.xHeight * 100)
                ])
              )
          },
          look.text,
          (look.inner ?? []).map(([text, own]: any, i: number) =>
            create(Text, { key: i, style: own }, text)
          )
        )
      );
    })
  );
  return { view, told };
};

export const textCases = (told: Record<string, any>): Case[] =>
  Object.keys(looks).map((name) => ({
    id: `Android text ${name}`,
    covers: looks[name].covers,
    run: async () => {
      for (let i = 0; i < 50 && !(told[name]?.size && told[name]?.lines); i++) {
        await wait(100);
      }
      return told[name];
    }
  }));
