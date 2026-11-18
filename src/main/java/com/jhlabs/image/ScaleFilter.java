/*
 ** Copyright 2005 Huxtable.com. All rights reserved.
 */

package com.jhlabs.image;

import java.awt.Rectangle;
import java.awt.geom.Rectangle2D;
import java.awt.image.AreaAveragingScaleFilter;
import java.awt.image.BufferedImage;
import java.awt.image.FilteredImageSource;
import java.awt.image.ImagingOpException;
import java.awt.image.PixelGrabber;

/**
 * Scales an image using the area-averaging algorithm, which can't be done with {@link java.awt.image.AffineTransformOp}.
 *
 * @author Jerry Huxtable
 * @author Gunnar Hillert
 */
public class ScaleFilter extends AbstractBufferedImageOp {

	private final int width;
	private final int height;

	public ScaleFilter() {
		this(32, 32);
	}

	public ScaleFilter(int width, int height) {
		if (width <= 0 || height <= 0) {
			throw new IllegalArgumentException("Scale dimensions must be positive");
		}
		this.width = width;
		this.height = height;
	}

	@Override
	public Rectangle2D getBounds2D(BufferedImage src) {
		return new Rectangle(0, 0, this.width, this.height);
	}

	@Override
	public BufferedImage filter(BufferedImage src, BufferedImage dst) {
		int[] pixels = new int[Math.multiplyExact(this.width, this.height)];
		FilteredImageSource scaled = new FilteredImageSource(src.getSource(), new AreaAveragingScaleFilter(this.width, this.height));
		PixelGrabber grabber = new PixelGrabber(scaled, 0, 0, this.width, this.height, pixels, 0, this.width);
		try {
			if (!grabber.grabPixels()) {
				throw new ImagingOpException("Unable to read scaled pixels");
			}
		}
		catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException("Interrupted while scaling image", ex);
		}
		if (dst == null) {
			dst = createCompatibleDestImage(src, null);
		}
		dst.setRGB(0, 0, Math.min(this.width, dst.getWidth()), Math.min(this.height, dst.getHeight()), pixels, 0, this.width);
		return dst;
	}

	@Override
	public String toString() {
		return "Distort/Scale";
	}

}
