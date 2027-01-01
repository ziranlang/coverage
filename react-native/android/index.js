// Runs the element cases in stock React Native, one full-size screen per component, and
// with phone.py the cases that only a phone can answer.
import React from "react";
import * as native from "react-native";
import { measure } from "../case.ts";
import { elements, tree, types } from "../elements.ts";
import { stockCases } from "./screens.ts";

const { AppRegistry, Dimensions, I18nManager, Linking, PixelRatio, Platform, View } =
  native;
const phone = stockCases(React, native);
// Logcat cuts long lines.
const parts = (line) => {
  while (line.length > 900) {
    console.log("part " + line.slice(0, 900));
    line = line.slice(900);
  }
  console.log("last " + line);
};
const components = [...new Set(Object.values(types))];
const trees = Object.fromEntries(components.map((name) => [name, {}]));

function Screen() {
  React.useEffect(() => {
    setTimeout(async () => {
      const { width, height } = Dimensions.get("screen");
      const { major, minor, patch } = Platform.constants.reactNativeVersion;
      const version = `${major}.${minor}.${patch}`;
      const host = { version, api: Platform.Version, density: PixelRatio.get() };
      console.log("host", JSON.stringify({ ...host, width, height }));
      await measure(
        elements(() => trees),
        (line) => console.log(line)
      );
    }, 1000);
  }, []);
  return React.createElement(
    View,
    { style: { flex: 1 } },
    components.map((name) =>
      React.createElement(
        View,
        { key: name, style: { position: "absolute", inset: 0 } },
        tree(React.createElement, native, name, trees[name])
      )
    )
  );
}

function Phone() {
  React.useEffect(() => {
    setTimeout(async () => {
      await measure(phone.cases, parts);
      I18nManager.forceRTL(true);
    }, 1000);
  }, []);
  return React.createElement(phone.Screen);
}

// phone.py starts the app with a link.
function App() {
  const [link, setLink] = React.useState();
  React.useEffect(() => {
    Linking.getInitialURL().then((url) => setLink(url ?? ""));
  }, []);
  return link === undefined ? null : React.createElement(link ? Phone : Screen);
}

AppRegistry.registerComponent("ElementCases", () => App);
