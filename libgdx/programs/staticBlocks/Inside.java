package staticBlocks;

public class Inside { static class Deep { static int made; String text = "deep"; static { made = 10; } Deep() { made++; } } }
