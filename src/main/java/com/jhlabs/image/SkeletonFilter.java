/*
 ** Copyright 2005 Huxtable.com. All rights reserved.
 */

package com.jhlabs.image;

import java.awt.Rectangle;
import java.util.Arrays;

// Based on an algorithm by Zhang and Suen (CACM, March 1984, 236-239).
public class SkeletonFilter extends BinaryFilter {

	private static final byte[] skeletonTable = {
			0, 0, 0, 1, 0, 0, 1, 3, 0, 0, 3, 1, 1, 0, 1, 3,
			0, 0, 0, 0, 0, 0, 0, 0, 2, 0, 2, 0, 3, 0, 3, 3,
			0, 0, 0, 0, 0, 0, 0, 0, 3, 0, 0, 0, 0, 0, 0, 0,
			2, 0, 0, 0, 0, 0, 0, 0, 2, 0, 0, 0, 3, 0, 2, 2,
			0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
			0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
			2, 0, 0, 0, 0, 0, 0, 0, 2, 0, 0, 0, 2, 0, 0, 0,
			3, 0, 0, 0, 0, 0, 0, 0, 3, 0, 0, 0, 3, 0, 2, 0,
			0, 1, 3, 1, 0, 0, 1, 3, 0, 0, 0, 0, 0, 0, 0, 1,
			0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1,
			3, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
			2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
			2, 3, 1, 3, 0, 0, 1, 3, 0, 0, 0, 0, 0, 0, 0, 1,
			0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
			2, 3, 0, 1, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0,
			3, 3, 0, 1, 0, 0, 0, 0, 2, 2, 0, 0, 2, 0, 0, 0
	};

	public SkeletonFilter() {
		this.newColor = 0xffffffff;
	}

	@Override
	protected int[] filterPixels(int width, int height, int[] inPixels, Rectangle transformedSpace) {
		int[] outPixels = new int[width * height];
		if (this.iterations <= 0) {
			return outPixels;
		}
		int black = 0xff000000;
		for (int i = 0; i < this.iterations; i++) {
			int count = 0;
			for (int pass = 0; pass < 2; pass++) {
				for (int y = 1; y < height - 1; y++) {
					int offset = y * width + 1;
					for (int x = 1; x < width - 1; x++) {
						int pixel = inPixels[offset];
						if (pixel == black) {
							int tableIndex = 0;

							if (inPixels[offset - width - 1] == black) {
								tableIndex |= 1;
							}
							if (inPixels[offset - width] == black) {
								tableIndex |= 2;
							}
							if (inPixels[offset - width + 1] == black) {
								tableIndex |= 4;
							}
							if (inPixels[offset + 1] == black) {
								tableIndex |= 8;
							}
							if (inPixels[offset + width + 1] == black) {
								tableIndex |= 16;
							}
							if (inPixels[offset + width] == black) {
								tableIndex |= 32;
							}
							if (inPixels[offset + width - 1] == black) {
								tableIndex |= 64;
							}
							if (inPixels[offset - 1] == black) {
								tableIndex |= 128;
							}
							int code = skeletonTable[tableIndex];
							if (pass == 1) {
								if (code == 2 || code == 3) {
									if (this.colormap != null) {
										pixel = this.colormap.getColor((float) i / this.iterations);
									}
									else {
										pixel = this.newColor;
									}
									count++;
								}
							}
							else {
								if (code == 1 || code == 3) {
									if (this.colormap != null) {
										pixel = this.colormap.getColor((float) i / this.iterations);
									}
									else {
										pixel = this.newColor;
									}
									count++;
								}
							}
						}
						outPixels[offset++] = pixel;
					}
				}
				if (i == 0 && pass == 0) {
					// The first pass reads the source border. Subsequent passes use a transparent border.
					clearBorder(inPixels, width, height);
				}
				int[] previous = inPixels;
				inPixels = outPixels;
				outPixels = previous;
			}
			if (count == 0) {
				break;
			}
		}
		return inPixels;
	}

	private static void clearBorder(int[] pixels, int width, int height) {
		Arrays.fill(pixels, 0, width, 0);
		Arrays.fill(pixels, pixels.length - width, pixels.length, 0);
		for (int y = 1; y < height - 1; y++) {
			pixels[y * width] = 0;
			pixels[(y + 1) * width - 1] = 0;
		}
	}

	@Override
	public String toString() {
		return "Binary/Skeletonize...";
	}

}

