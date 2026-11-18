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

import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import com.jhlabs.math.FFT;

/**
 * A filter which use FFTs to simulate lens blur on an image.
 *
 * @author Jerry Huxtable
 * @author Gunnar Hillert
 */
public class LensBlurFilter extends AbstractBufferedImageOp {

	private static final int MAX_RADIUS = 127;

	private float radius = 10;
	private float bloom = 2;
	private float bloomThreshold = 192;
	private final float angle = 0;
	private int sides = 5;

	/**
	 * Set the radius of the kernel, and hence the amount of blur.
	 * @param radius the radius in pixels, from 0 to 127 inclusive
	 * @throws IllegalArgumentException if the radius is outside the supported range
	 */
	public void setRadius(float radius) {
		if (!Float.isFinite(radius) || radius < 0 || radius > MAX_RADIUS) {
			throw new IllegalArgumentException("Lens blur radius must be between 0 and 127");
		}
		this.radius = radius;
	}

	/**
	 * Get the radius of the kernel.
	 * @return the radius
	 */
	public float getRadius() {
		return this.radius;
	}

	public void setSides(int sides) {
		this.sides = sides;
	}

	public int getSides() {
		return this.sides;
	}

	public void setBloom(float bloom) {
		this.bloom = bloom;
	}

	public float getBloom() {
		return this.bloom;
	}

	public void setBloomThreshold(float bloomThreshold) {
		this.bloomThreshold = bloomThreshold;
	}

	public float getBloomThreshold() {
		return this.bloomThreshold;
	}


	@Override
	public BufferedImage filter(BufferedImage src, BufferedImage dst) {
		int width = src.getWidth();
		int height = src.getHeight();
		int rows = 1;
		int cols = 1;
		int log2rows = 0;
		int log2cols = 0;
		int iradius = (int) Math.ceil(this.radius);
		int overlap = 2 * iradius;
		// On large images, let at least half of each full tile contribute to the output.
		int outputTileSize = Math.max(64, overlap);
		int tileWidth = overlap + Math.min(width, outputTileSize);
		int tileHeight = overlap + Math.min(height, outputTileSize);

		if (dst == null) {
			dst = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		}
		if (iradius == 0) {
			Graphics2D g = dst.createGraphics();
			try {
				g.setComposite(AlphaComposite.Src);
				g.drawImage(src, 0, 0, null);
			}
			finally {
				g.dispose();
			}
			return dst;
		}

		while (rows < tileHeight) {
			rows *= 2;
			log2rows++;
		}
		while (cols < tileWidth) {
			cols *= 2;
			log2cols++;
		}
		int w = cols;
		int h = rows;

		int stepX = w - overlap;
		int stepY = h - overlap;

		FFT fft = new FFT(Math.max(log2rows, log2cols));

		int[] rgb = new int[w * h];
		float[][] mask = new float[2][w * h];
		float[][] gb = new float[2][w * h];
		float[][] ar = new float[2][w * h];

		// Create the kernel
		double polyAngle = Math.PI / this.sides;
		double polyScale = 1.0f / Math.cos(polyAngle);
		double r2 = this.radius * this.radius;
		double rangle = Math.toRadians(this.angle);
		float total = 0;
		int i = 0;
		for (int y = 0; y < h; y++) {
			for (int x = 0; x < w; x++) {
				double dx = x - w / 2f;
				double dy = y - h / 2f;
				double r = dx * dx + dy * dy;
				double f = (r < r2) ? 1 : 0;
				if (f != 0) {
					r = Math.sqrt(r);
					if (this.sides != 0) {
						double a = Math.atan2(dy, dx) + rangle;
						a = ImageMath.mod(a, polyAngle * 2) - polyAngle;
						f = Math.cos(a) * polyScale;
					}
					else {
						f = 1;
					}
					f = ((f * r) < this.radius) ? 1 : 0;
				}
				total += (float) f;

				mask[0][i] = (float) f;
				mask[1][i] = 0;
				i++;
			}
		}

		// Normalize the kernel
		i = 0;
		for (int y = 0; y < h; y++) {
			for (int x = 0; x < w; x++) {
				mask[0][i] /= total;
				i++;
			}
		}

		fft.transform2D(mask[0], mask[1], w, h, true);

		for (int outputY = 0; outputY < height; outputY += Math.min(stepY, height - outputY)) {
			for (int outputX = 0; outputX < width; outputX += Math.min(stepX, width - outputX)) {

				// Clip the tile to the image bounds
				int tx = outputX - iradius;
				int ty = outputY - iradius;
				int tw = w;
				int th = h;
				int fx = 0;
				int fy = 0;
				if (tx < 0) {
					tw += tx;
					fx -= tx;
					tx = 0;
				}
				if (ty < 0) {
					th += ty;
					fy -= ty;
					ty = 0;
				}
				tw = Math.min(tw, width - tx);
				th = Math.min(th, height - ty);
				src.getRGB(tx, ty, tw, th, rgb, fy * w + fx, w);

				// Create a float array from the pixels. Any pixels off the edge of the source image get duplicated from the edge.
				i = 0;
				for (int y = 0; y < h; y++) {
					int j = ImageMath.clamp(y, fy, fy + th - 1) * w;
					for (int x = 0; x < w; x++) {
						int k = j + ImageMath.clamp(x, fx, fx + tw - 1);

						ar[0][i] = ((rgb[k] >> 24) & 0xff);
						float r = ((rgb[k] >> 16) & 0xff);
						float g = ((rgb[k] >> 8) & 0xff);
						float b = (rgb[k] & 0xff);

						// Bloom...
						if (r > this.bloomThreshold) {
							r *= this.bloom;
						}
//							r = bloomThreshold + (r-bloomThreshold) * bloom;
						if (g > this.bloomThreshold) {
							g *= this.bloom;
						}
//							g = bloomThreshold + (g-bloomThreshold) * bloom;
						if (b > this.bloomThreshold) {
							b *= this.bloom;
						}
//							b = bloomThreshold + (b-bloomThreshold) * bloom;

						ar[1][i] = r;
						gb[0][i] = g;
						gb[1][i] = b;

						i++;
					}
				}

				// Transform into frequency space
				fft.transform2D(ar[0], ar[1], cols, rows, true);
				fft.transform2D(gb[0], gb[1], cols, rows, true);

				// Multiply the transformed pixels by the transformed kernel
				i = 0;
				for (int y = 0; y < h; y++) {
					for (int x = 0; x < w; x++) {
						float re = ar[0][i];
						float im = ar[1][i];
						float rem = mask[0][i];
						float imm = mask[1][i];
						ar[0][i] = re * rem - im * imm;
						ar[1][i] = re * imm + im * rem;

						re = gb[0][i];
						im = gb[1][i];
						gb[0][i] = re * rem - im * imm;
						gb[1][i] = re * imm + im * rem;
						i++;
					}
				}

				// Transform back
				fft.transform2D(ar[0], ar[1], cols, rows, false);
				fft.transform2D(gb[0], gb[1], cols, rows, false);

				// Convert back to RGB pixels, with quadrant remapping
				int rowFlip = h >> 1;
				int colFlip = w >> 1;
				int index = 0;

				//FIXME-don't bother converting pixels off image edges
				for (int y = 0; y < h; y++) {
					int ym = y ^ rowFlip;
					int yi = ym * cols;
					for (int x = 0; x < w; x++) {
						int xm = yi + (x ^ colFlip);
						int a = (int) ar[0][xm];
						int r = (int) ar[1][xm];
						int g = (int) gb[0][xm];
						int b = (int) gb[1][xm];

						// Clamp high pixels due to blooming
						if (r > 255) {
							r = 255;
						}
						if (g > 255) {
							g = 255;
						}
						if (b > 255) {
							b = 255;
						}
						int argb = (a << 24) | (r << 16) | (g << 8) | b;
						rgb[index++] = argb;
					}
				}

				// Clip to the output image
				tw = Math.min(stepX, width - outputX);
				th = Math.min(stepY, height - outputY);
				dst.setRGB(outputX, outputY, tw, th, rgb, iradius * w + iradius, w);
			}
		}
		return dst;
	}

	@Override
	public String toString() {
		return "Blur/Lens Blur...";
	}
}
