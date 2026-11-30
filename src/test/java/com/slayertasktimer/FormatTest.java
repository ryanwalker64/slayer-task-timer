package com.slayertasktimer;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class FormatTest
{
	@Test
	public void xpIsExactBelowTenThousandAndShortenedAbove()
	{
		assertEquals("0", Format.xp(0));
		assertEquals("3,360", Format.xp(3_360));
		assertEquals("9,999", Format.xp(9_999));
		assertEquals("10.0K", Format.xp(10_000));
		assertEquals("12.3K", Format.xp(12_345));
		assertEquals("99.9K", Format.xp(99_949));
		assertEquals("100K", Format.xp(99_950));
		assertEquals("123K", Format.xp(123_456));
		assertEquals("999K", Format.xp(999_499));
		assertEquals("1.0M", Format.xp(999_500));
		assertEquals("1.2M", Format.xp(1_234_567));
	}
}
