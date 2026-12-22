package com.tonic.vitablackjack;

public enum BlackjackTarget
{
	ANY("Any blackjack NPC"),
	MENAPHITE_THUG("Menaphite Thug"),
	BANDIT("Bandit"),
	CUSTOM("Custom name");

	private final String label;

	BlackjackTarget(String label)
	{
		this.label = label;
	}

	@Override
	public String toString()
	{
		return label;
	}
}
