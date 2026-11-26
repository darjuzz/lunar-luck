package com.lunarluck;

import java.awt.Color;
import lombok.Value;

@Value
class LuckStats
{
	// One unique roll per moon defeated
	private static final double P = 1.0 / 56.0;
	private static final Color BLOOD = new Color(224, 86, 76);
	private static final Color BLUE = new Color(115, 171, 255);
	private static final Color GOLD = new Color(236, 189, 79);

	int chests;
	int uniques;
	double average;
	boolean dry;
	double percent;
	String verdict;
	Color color;

	static LuckStats of(int chests, int uniques, int moons)
	{
		chests = Math.max(0, chests);
		final int k = Math.max(0, uniques);
		final int n = chests * Math.max(1, Math.min(3, moons));

		// Binomial(n, P): share of accounts with fewer than k uniques, and with exactly k
		final double q = 1 - P;
		double pmf = Math.exp(n * Math.log(q));
		double below = 0;
		for (int i = 0; i < k && i < n; i++)
		{
			below += pmf;
			pmf = pmf * (n - i) / (i + 1) * P / q;
		}
		final double at = k <= n ? pmf : 0;
		final double drier = Math.max(0, 1 - below - at);
		final double score = below + at / 2;

		final String verdict;
		final Color color;
		if (score < 0.01)
		{
			verdict = "Cursed";
			color = BLOOD;
		}
		else if (score < 0.10)
		{
			verdict = "Bone dry";
			color = BLOOD;
		}
		else if (score < 0.30)
		{
			verdict = "Dry";
			color = BLOOD;
		}
		else if (score < 0.70)
		{
			verdict = "On rate";
			color = BLUE;
		}
		else if (score < 0.90)
		{
			verdict = "Spooned";
			color = GOLD;
		}
		else
		{
			verdict = "Very spooned";
			color = GOLD;
		}

		final boolean dry = score < 0.5;
		return new LuckStats(chests, k, n * P, dry, (dry ? drier : below) * 100, verdict, color);
	}
}
