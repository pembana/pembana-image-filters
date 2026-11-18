/*
 * MIT License
 *
 * Copyright (c) 2026 Gunnar Hillert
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
package com.hillert.image.filters;

import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;

import com.jhlabs.image.LensBlurFilter;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class LensBlurFilterTests {

	@Test
	void rejectsRadiiOutsideTheSupportedRange() {
		LensBlurFilter filter = new LensBlurFilter();
		for (float radius : new float[] { -1, 127.1f, 128, Float.POSITIVE_INFINITY, Float.NaN }) {
			assertThatIllegalArgumentException().isThrownBy(() -> filter.setRadius(radius));
		}
	}

	@Test
	void coversTheWholeImageAtTheMaximumRadiusAndOnRectangularTiles() {
		assertSolidImage(5, 3, 127);
		assertSolidImage(137, 3, 2);
		assertSolidImage(3, 137, 2);
	}

	@Test
	void largeRadiiProduceWholeStripsPerTile() {
		int width = 259;
		AtomicInteger tileWrites = new AtomicInteger();
		BufferedImage destination = new BufferedImage(width, 1, BufferedImage.TYPE_INT_ARGB) {
			@Override
			public void setRGB(int x, int y, int w, int h, int[] pixels, int offset, int stride) {
				tileWrites.incrementAndGet();
				super.setRGB(x, y, w, h, pixels, offset, stride);
			}
		};
		BufferedImage source = new BufferedImage(width, 1, BufferedImage.TYPE_INT_ARGB);
		int[] pixels = new int[width];
		Arrays.fill(pixels, 0x80402010);
		source.setRGB(0, 0, width, 1, pixels, 0, width);
		LensBlurFilter filter = new LensBlurFilter();
		filter.setRadius(127);
		filter.filter(source, destination);
		assertThat(destination.getRGB(0, 0, width, 1, null, 0, width)).containsExactly(pixels);
		assertThat(tileWrites.get()).isLessThanOrEqualTo(2);
	}

	private void assertSolidImage(int width, int height, float radius) {
		BufferedImage source = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		int[] pixels = new int[width * height];
		Arrays.fill(pixels, 0x80402010);
		source.setRGB(0, 0, width, height, pixels, 0, width);
		LensBlurFilter filter = new LensBlurFilter();
		filter.setRadius(radius);
		assertThat(filter.filter(source, null).getRGB(0, 0, width, height, null, 0, width)).containsExactly(pixels);
	}

	@Test
	void zeroRadiusCopiesTheSourceIncludingTransparency() {
		BufferedImage source = new BufferedImage(2, 1, BufferedImage.TYPE_INT_ARGB);
		source.setRGB(1, 0, 0x80664422);
		BufferedImage destination = new BufferedImage(2, 1, BufferedImage.TYPE_INT_ARGB);
		destination.setRGB(0, 0, -1);
		LensBlurFilter filter = new LensBlurFilter();
		filter.setRadius(0);
		assertThat(filter.filter(source, destination).getRGB(0, 0, 2, 1, null, 0, 2)).containsExactly(0, 0x80664422);
	}

}
