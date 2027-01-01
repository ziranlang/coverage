import { createApplication } from "ziran/gdx/game";
import { ApplicationType } from "ziran/gdx/contracts";
import { Sounds } from "./Sounds.java";

export function main() {
  const game = new Sounds();
  const host = createApplication(game, ApplicationType.Desktop);
  for (let frame = 0; frame < 300 && !game.finished(); frame++) {
    host.frame(frame * 16, 100, 100);
  }
  host.dispose();
}
