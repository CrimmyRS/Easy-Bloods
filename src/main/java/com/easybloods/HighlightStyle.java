package com.easybloods;

public enum HighlightStyle
{
	GLOW("Glow outline"),
	BOX("Filled box");

	private final String text;

	HighlightStyle(String text)
	{
		this.text = text;
	}

	@Override
	public String toString()
	{
		return text;
	}
}
