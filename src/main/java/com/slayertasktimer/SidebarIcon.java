package com.slayertasktimer;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/** The sidebar button picture: the Slayer skill icon with a small clock in the corner. */
final class SidebarIcon
{
	private static final int SIZE = 32;
	private static final int CLOCK_DIAMETER = 17;

	private SidebarIcon()
	{
	}

	static BufferedImage create(BufferedImage slayerIcon)
	{
		final BufferedImage image = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
		final Graphics2D g = image.createGraphics();
		g.drawImage(slayerIcon, 1, 0, null);

		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
		final int x = SIZE - CLOCK_DIAMETER - 1;
		final int y = SIZE - CLOCK_DIAMETER - 1;
		final float cx = x + CLOCK_DIAMETER / 2f;
		final float cy = y + CLOCK_DIAMETER / 2f;

		// Dark rim, pale face.
		g.setColor(new Color(30, 26, 20));
		g.fillOval(x - 1, y - 1, CLOCK_DIAMETER + 2, CLOCK_DIAMETER + 2);
		g.setColor(new Color(240, 232, 205));
		g.fillOval(x + 1, y + 1, CLOCK_DIAMETER - 2, CLOCK_DIAMETER - 2);

		// Hands at roughly ten past twelve.
		g.setColor(new Color(30, 26, 20));
		g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.drawLine(Math.round(cx), Math.round(cy), Math.round(cx), Math.round(cy - 5));
		g.drawLine(Math.round(cx), Math.round(cy), Math.round(cx + 4), Math.round(cy + 2));
		g.dispose();
		return image;
	}
}
