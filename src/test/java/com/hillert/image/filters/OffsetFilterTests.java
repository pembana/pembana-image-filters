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

import com.jhlabs.image.OffsetFilter;
import com.jhlabs.image.TransformFilter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.Timeout.ThreadMode;

import static org.assertj.core.api.Assertions.assertThat;

class OffsetFilterTests {

	@Test
	@Timeout(value = 5, threadMode = ThreadMode.SEPARATE_THREAD)
	void normalizesExtremeOffsetsForEachImageAndRetainsTheConfiguredOffsets() {
		OffsetFilter filter = new OffsetFilter(Integer.MIN_VALUE, Integer.MAX_VALUE, true);
		BufferedImage first = filter.filter(numberedImage(3, 2), null);
		assertThat(first.getRGB(0, 0, 3, 2, null, 0, 3)).containsExactly(
				0xff000006, 0xff000004, 0xff000005, 0xff000003, 0xff000001, 0xff000002);

		BufferedImage second = filter.filter(numberedImage(5, 1), null);
		assertThat(second.getRGB(0, 0, 5, 1, null, 0, 5)).containsExactly(
				0xff000004, 0xff000005, 0xff000001, 0xff000002, 0xff000003);
		assertThat(filter.getXOffset()).isEqualTo(Integer.MIN_VALUE);
		assertThat(filter.getYOffset()).isEqualTo(Integer.MAX_VALUE);
	}

	@Test
	void usesTheEdgeActionWhenWrappingIsDisabled() {
		OffsetFilter filter = new OffsetFilter(1, 0, false);
		BufferedImage source = numberedImage(3, 1);
		assertThat(filter.filter(source, null).getRGB(0, 0, 3, 1, null, 0, 3))
				.containsExactly(0, 0xff000001, 0xff000002);
		filter.setEdgeAction(TransformFilter.CLAMP);
		assertThat(filter.filter(source, null).getRGB(0, 0, 3, 1, null, 0, 3))
				.containsExactly(0xff000001, 0xff000001, 0xff000002);
		filter.setXOffset(Integer.MIN_VALUE);
		assertThat(filter.filter(source, null).getRGB(0, 0, 3, 1, null, 0, 3))
				.containsExactly(0xff000003, 0xff000003, 0xff000003);
	}

	private BufferedImage numberedImage(int width, int height) {
		BufferedImage source = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				source.setRGB(x, y, 0xff000000 | (y * width + x + 1));
			}
		}
		return source;
	}

}
