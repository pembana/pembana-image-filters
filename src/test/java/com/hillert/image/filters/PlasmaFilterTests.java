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

import com.jhlabs.image.PlasmaFilter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.Timeout.ThreadMode;

import static org.assertj.core.api.Assertions.assertThat;

class PlasmaFilterTests {

	@Test
	@Timeout(value = 5, threadMode = ThreadMode.SEPARATE_THREAD)
	void completesSinglePixelsAndFillsBothOrientationsOfThinStrips() {
		assertSolidPlasma(1, 1);
		assertSolidPlasma(1, 513);
		assertSolidPlasma(513, 1);
		assertSolidPlasma(2, 513);
		assertSolidPlasma(513, 2);
	}

	private void assertSolidPlasma(int width, int height) {
		int[] pixels = new int[width * height];
		Arrays.fill(pixels, 0xff4488cc);
		BufferedImage source = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		source.setRGB(0, 0, width, height, pixels, 0, width);
		PlasmaFilter filter = new PlasmaFilter();
		filter.setUseImageColors(true);
		filter.setColormap(null);
		filter.setTurbulence(0);
		BufferedImage result = filter.filter(source, null);
		assertThat(result.getRGB(0, 0, width, height, null, 0, width)).containsExactly(pixels);
	}

}
