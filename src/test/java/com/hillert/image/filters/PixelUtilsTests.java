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

import java.util.stream.IntStream;

import com.jhlabs.image.PixelUtils;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PixelUtilsTests {

	@Test
	void concurrentBlendsUseTheColorsFromTheirOwnInputs() {
		int[] modes = { PixelUtils.HUE, PixelUtils.SATURATION, PixelUtils.VALUE, PixelUtils.COLOR };
		int[] source = { 0xffff0000, 0xff808080, 0xff404040, 0xffff00ff };
		int[] background = { 0xff008000, 0xff0000ff, 0xff00ff00, 0xff808080 };
		int[] expected = { 0xff800000, 0xffffffff, 0xff004000, 0xff800080 };
		int[] blended = IntStream.range(0, 4096).parallel().map((i) -> {
			int mode = i % modes.length;
			return PixelUtils.combinePixels(source[mode], background[mode], modes[mode]);
		}).toArray();
		for (int i = 0; i < blended.length; i++) {
			assertThat(blended[i]).isEqualTo(expected[i % modes.length]);
		}
	}

}
