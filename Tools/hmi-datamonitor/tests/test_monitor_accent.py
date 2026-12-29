"""Check the monitor artwork recolouring. Needs a JDK, no supplier files."""
from pathlib import Path
import subprocess
import tempfile
import unittest

SOURCE = Path(__file__).resolve().parents[1] / 'src/moi3/datamonitor/MonitorAccent.java'
PROOF = r'''
package moi3.datamonitor;

import java.util.Arrays;

public class MonitorAccentProof {
    static void expect(int argb, int[] before, int... after) {
        byte[] source = bytes(before), copy = source.clone();
        byte[] actual = MonitorAccent.tint(source, argb);
        if (!Arrays.equals(actual, bytes(after))) throw new AssertionError(Arrays.toString(actual));
        if (!Arrays.equals(source, copy)) throw new AssertionError("source changed");
    }

    static byte[] bytes(int[] values) {
        byte[] result = new byte[values.length];
        for (int i = 0; i < values.length; i++) result[i] = (byte) values[i];
        return result;
    }

    public static void main(String[] args) {
        int[] art = {247, 97, 32, 200, 60, 60, 60, 255, 60, 62, 66, 255};
        expect(0xFFF76120, art, art);
        expect(0xFF2E8BFF, art, 46, 139, 255, 200, 60, 60, 60, 255, 60, 62, 66, 255);
        expect(0xFFFF140A, new int[]{255, 255, 255, 128}, 255, 20, 10, 128);
        if (MonitorAccent.color() != 0xFFF76120) throw new AssertionError("fallback");
    }
}
'''


class MonitorAccentTest(unittest.TestCase):
    def test_tint(self):
        with tempfile.TemporaryDirectory() as folder:
            proof = Path(folder) / 'MonitorAccentProof.java'
            proof.write_text(PROOF, encoding='utf-8')
            subprocess.run(['javac', '--release', '8', '-encoding', 'UTF-8', '-d', folder, str(SOURCE), str(proof)], check=True)
            subprocess.run(['java', '-cp', folder, 'moi3.datamonitor.MonitorAccentProof'], check=True)


if __name__ == '__main__':
    unittest.main()
