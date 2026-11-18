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

import com.hillert.image.filters.support.ImageTestUtils;
import com.jhlabs.image.GaussianFilter;
import com.jhlabs.image.SkeletonFilter;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Gunnar Hillert
 */
public class SkeletonFilterTests {

	@Test
	void multipleIterationsUseTheCompletedSecondPass() {
		int size = 9;
		BufferedImage source = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
		for (int y = 0; y < size; y++) {
			for (int x = 0; x < size; x++) {
				boolean inside = x >= 2 && x <= 6 && y >= 2 && y <= 6;
				source.setRGB(x, y, inside ? 0xff000000 : 0xffffffff);
			}
		}
		SkeletonFilter filter = new SkeletonFilter();
		BufferedImage first = filter.filter(source, null);
		int[] expected = filter.filter(first, null).getRGB(0, 0, size, size, null, 0, size);
		filter.setIterations(2);
		BufferedImage result = filter.filter(source, null);
		assertThat(result.getRGB(0, 0, size, size, null, 0, size)).containsExactly(expected);
		assertThat(expected).isNotEqualTo(first.getRGB(0, 0, size, size, null, 0, size));
		assertThat(result.getRGB(0, 0)).isZero();
		assertThat(source.getRGB(0, 0)).isEqualTo(0xffffffff);
	}

	/**
	 * Entry point for the program, which demonstrates the application of a {@link GaussianFilter} on an image and
	 * displays the original and processed images side by side.
	 * @param args command-line arguments (not used in this program)
	 */
	public static void main(final String[] args) {
		final BufferedImage originalImage = ImageTestUtils.loadImage(ImageTestUtils.TEST_IMAGE_RESOURCE);
		final SkeletonFilter skeletonFilter = new SkeletonFilter();
		final BufferedImage skeletonFilterImage = skeletonFilter.filter(originalImage, null);
		ImageTestUtils.showSwingUI(
				originalImage, skeletonFilterImage, "Skeleton Filter Preview");
	}
}

