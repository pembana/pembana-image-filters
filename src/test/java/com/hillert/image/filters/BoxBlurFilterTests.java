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

import com.jhlabs.image.BoxBlurFilter;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class BoxBlurFilterTests {

	@Test
	void matchesAClampedWindowForSmallAndLargeRadii() {
		int[] input = { 0x10448375, 0x9a623003, 0xff020c9a, 0x7f48a603, 0x113466ab, 0xfc965427 };
		for (int radius : new int[] { 0, 1, 2, 31, 32, 75 }) {
			int[] output = new int[input.length];
			BoxBlurFilter.blur(input, output, 3, 2, radius);
			for (int y = 0; y < 2; y++) {
				for (int x = 0; x < 3; x++) {
					assertThat(output[x * 2 + y]).isEqualTo(average(input, x, y, radius));
				}
			}
		}
	}

	private int average(int[] input, int x, int y, int radius) {
		int argb = 0;
		for (int shift = 0; shift <= 24; shift += 8) {
			int sum = 0;
			for (int offset = -radius; offset <= radius; offset++) {
				int sample = input[y * 3 + Math.max(0, Math.min(2, x + offset))];
				sum += (sample >>> shift) & 255;
			}
			argb |= (sum / (2 * radius + 1)) << shift;
		}
		return argb;
	}

	@Test
	void handlesTheFullIntegerRadiusOnASmallImage() {
		BufferedImage source = new BufferedImage(2, 1, BufferedImage.TYPE_INT_ARGB);
		source.setRGB(0, 0, 2, 1, new int[] { 0xff000000, 0xffffffff }, 0, 2);
		BoxBlurFilter filter = new BoxBlurFilter();
		filter.setRadius(Integer.MAX_VALUE);
		filter.setIterations(2);
		assertThat(filter.filter(source, null).getRGB(0, 0, 2, 1, null, 0, 2)).containsExactly(0xff7f7f7f, 0xff7f7f7f);
		assertThatIllegalArgumentException().isThrownBy(() -> filter.setRadius(-1));
	}

}
