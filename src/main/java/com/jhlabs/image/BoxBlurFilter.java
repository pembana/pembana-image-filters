/*
 * MIT License
 *
 * Copyright (c) 2025 Jerry Huxtable
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 *
 */
package com.jhlabs.image;

import java.awt.image.BufferedImage;

/**
 * A filter which performs a box blur on an image. The horizontal and vertical blurs can be specified separately
 * and a number of iterations can be given which allows an approximation to Gaussian blur.
 *
 * @author Jerry Huxtable
 * @author Gunnar Hillert
 */
public class BoxBlurFilter extends AbstractBufferedImageOp {

	private static final int MAX_DIVIDE_TABLE_ENTRIES = 16 * 1024;

	private int hRadius;
	private int vRadius;
	private int iterations = 1;

	@Override
	public BufferedImage filter(BufferedImage src, BufferedImage dst) {
		int width = src.getWidth();
		int height = src.getHeight();

		if (dst == null) {
			dst = createCompatibleDestImage(src, null);
		}

		int[] inPixels = new int[width * height];
		int[] outPixels = new int[width * height];
		getRGB(src, 0, 0, width, height, inPixels);

		if (this.iterations > 0) {
			int[] horizontalTable = createDivideTable(this.hRadius);
			int[] verticalTable = (this.hRadius == this.vRadius) ? horizontalTable : createDivideTable(this.vRadius);
			for (int i = 0; i < this.iterations; i++) {
				blur(inPixels, outPixels, width, height, this.hRadius, horizontalTable);
				blur(outPixels, inPixels, height, width, this.vRadius, verticalTable);
			}
		}

		setRGB(dst, 0, 0, width, height, inPixels);
		return dst;
	}

	public static void blur(int[] in, int[] out, int width, int height, int radius) {
		blur(in, out, width, height, radius, createDivideTable(radius));
	}

	private static int[] createDivideTable(int radius) {
		checkRadius(radius);
		long window = 2L * radius + 1;
		if (window * 256 > MAX_DIVIDE_TABLE_ENTRIES) {
			return null;
		}
		int[] table = new int[(int) window * 256];
		for (int i = 0; i < table.length; i++) {
			table[i] = i / (int) window;
		}
		return table;
	}

	private static void blur(int[] in, int[] out, int width, int height, int radius, int[] divide) {
		long window = 2L * radius + 1;
		int last = width - 1;
		int right = Math.min(radius, last);
		long leftWeight = (long) radius + 1;
		long rightWeight = radius - right;
		int inIndex = 0;

		for (int y = 0; y < height; y++) {
			int firstPixel = in[inIndex];
			int lastPixel = in[inIndex + last];
			long ta = (firstPixel >>> 24) * leftWeight + (lastPixel >>> 24) * rightWeight;
			long tr = ((firstPixel >> 16) & 0xff) * leftWeight + ((lastPixel >> 16) & 0xff) * rightWeight;
			long tg = ((firstPixel >> 8) & 0xff) * leftWeight + ((lastPixel >> 8) & 0xff) * rightWeight;
			long tb = (firstPixel & 0xff) * leftWeight + (lastPixel & 0xff) * rightWeight;
			for (int i = 1; i <= right; i++) {
				int rgb = in[inIndex + i];
				ta += (rgb >> 24) & 0xff;
				tr += (rgb >> 16) & 0xff;
				tg += (rgb >> 8) & 0xff;
				tb += rgb & 0xff;
			}

			int outIndex = y;
			for (int x = 0; x < width; x++) {
				if (divide == null) {
					out[outIndex] = (int) (ta / window) << 24 | (int) (tr / window) << 16 | (int) (tg / window) << 8 | (int) (tb / window);
				}
				else {
					out[outIndex] = divide[(int) ta] << 24 | divide[(int) tr] << 16 | divide[(int) tg] << 8 | divide[(int) tb];
				}
				int i1 = (int) Math.min((long) x + radius + 1, last);
				int i2 = Math.max(x - radius, 0);
				int rgb1 = in[inIndex + i1];
				int rgb2 = in[inIndex + i2];

				ta += ((rgb1 >> 24) & 0xff) - ((rgb2 >> 24) & 0xff);
				tr += ((rgb1 & 0xff0000) - (rgb2 & 0xff0000)) >> 16;
				tg += ((rgb1 & 0xff00) - (rgb2 & 0xff00)) >> 8;
				tb += (rgb1 & 0xff) - (rgb2 & 0xff);
				outIndex += height;
			}
			inIndex += width;
		}
	}

	public void setHRadius(int hRadius) {
		checkRadius(hRadius);
		this.hRadius = hRadius;
	}

	public int getHRadius() {
		return this.hRadius;
	}

	public void setVRadius(int vRadius) {
		checkRadius(vRadius);
		this.vRadius = vRadius;
	}

	public int getVRadius() {
		return this.vRadius;
	}

	public void setRadius(int radius) {
		checkRadius(radius);
		this.hRadius = radius;
		this.vRadius = radius;
	}

	public int getRadius() {
		return this.hRadius;
	}

	private static void checkRadius(int radius) {
		if (radius < 0) {
			throw new IllegalArgumentException("Box blur radius must be nonnegative");
		}
	}

	public void setIterations(int iterations) {
		this.iterations = iterations;
	}

	public int getIterations() {
		return this.iterations;
	}

	@Override
	public String toString() {
		return "Blur/Box Blur...";
	}
}
