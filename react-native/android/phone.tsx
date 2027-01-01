import React from "../../../../modules/react/index.c";
import * as native from "../../../../modules/react/native.c";
import { AppRegistry, View } from "../../../../modules/react/native.c";
import { measure } from "../case.ts";
import { stockCases } from "./screens.ts";

/* The cases of screens.ts here. phone.py starts this app twice. */
const { Screen, cases } = stockCases(React, native);
const parts = (line: string) => {
  while (line.length > 900) {
    console.log("part " + line.slice(0, 900));
    line = line.slice(900);
  }
  console.log("last " + line);
};

function Phone() {
  React.useEffect(() => {
    setTimeout(async () => {
      await measure(cases, parts);
      native.I18nManager.forceRTL(true);
    }, 1000);
  }, []);
  return (
    <View style={{ flex: 1 }}>
      <Screen />
    </View>
  );
}

AppRegistry.registerComponent("phone", () => Phone);
