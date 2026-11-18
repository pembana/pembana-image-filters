/*
 ** Copyright 2005 Huxtable.com. All rights reserved.
 */

package com.jhlabs.image;

import java.awt.Rectangle;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.awt.image.ColorModel;

/**
 * A filter which acts as a superclass for filters which need to have the whole image in memory
 * to do their stuff.
 *
 * @author Jerry Huxtable
 * @author Gunnar Hillert
 */
public abstract class WholeImageFilter extends AbstractBufferedImageOp implements java.io.Serializable {

	private static final long serialVersionUID = 5831251842551042926L;

	protected Rectangle transformedSpace;
	protected Rectangle originalSpace;

	/**
	 * Construct a WholeImageFilter.
	 */
	public WholeImageFilter() {
	}

	@Override
	public Rectangle2D getBounds2D(BufferedImage src) {
		updateBounds(src);
		return new Rectangle(this.transformedSpace);
	}

	private void updateBounds(BufferedImage src) {
		this.originalSpace = new Rectangle(0, 0, src.getWidth(), src.getHeight());
		this.transformedSpace = new Rectangle(this.originalSpace);
		transformSpace(this.transformedSpace);
		checkPixelCount(this.originalSpace);
		checkPixelCount(this.transformedSpace);
	}

	private static void checkPixelCount(Rectangle bounds) {
		if (bounds.width <= 0 || bounds.height <= 0 || (long) bounds.width * bounds.height > Integer.MAX_VALUE) {
			throw new IllegalArgumentException("Image dimensions exceed the supported pixel array size: " + bounds.width + " x " + bounds.height);
		}
	}

	@Override
	public BufferedImage filter(BufferedImage src, BufferedImage dst) {
		int width = src.getWidth();
		int height = src.getHeight();
		updateBounds(src);

		if (dst == null) {
			ColorModel dstCM = src.getColorModel();
			dst = new BufferedImage(dstCM, dstCM.createCompatibleWritableRaster(this.transformedSpace.width, this.transformedSpace.height), dstCM.isAlphaPremultiplied(), null);
		}
		else if (dst.getWidth() < this.transformedSpace.width || dst.getHeight() < this.transformedSpace.height) {
			throw new IllegalArgumentException("Destination is smaller than the transformed image");
		}

		int[] inPixels = getRGB(src, 0, 0, width, height, null);
		inPixels = filterPixels(width, height, inPixels, this.transformedSpace);
		setRGB(dst, 0, 0, this.transformedSpace.width, this.transformedSpace.height, inPixels);

		return dst;
	}

	protected void transformSpace(Rectangle rect) {
	}

	protected abstract int[] filterPixels(int width, int height, int[] inPixels, Rectangle transformedSpace);
}

