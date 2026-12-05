package com.aiirik.playerexamine.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ExamineHistory
{
	private final Map<String, Entry> entries = new LinkedHashMap<>();

	public synchronized void record(String name, PlayerExamineData data, PlayerHiscoreData hiscores, int limit)
	{
		entries.remove(name);
		entries.put(name, new Entry(data, hiscores));
		trim(limit);
	}

	public synchronized void trim(int limit)
	{
		while (entries.size() > limit)
		{
			entries.remove(entries.keySet().iterator().next());
		}
	}

	public synchronized void captureHiscores(String name, PlayerExamineData data, PlayerHiscoreData hiscores)
	{
		if (find(name, data) != null)
		{
			entries.put(name, new Entry(data, hiscores));
		}
	}

	public synchronized Entry find(String name, PlayerExamineData data)
	{
		Entry entry = entries.get(name);
		return entry != null && entry.data == data ? entry : null;
	}

	public synchronized List<PlayerExamineData> newestFirst(int limit)
	{
		if (limit == 0)
		{
			return List.of();
		}
		List<PlayerExamineData> players = new ArrayList<>(entries.size());
		for (Entry entry : entries.values())
		{
			players.add(entry.data);
		}
		Collections.reverse(players);
		return List.copyOf(players.subList(0, Math.min(limit, players.size())));
	}

	public synchronized void clear()
	{
		entries.clear();
	}

	public static final class Entry
	{
		private final PlayerExamineData data;
		private final PlayerHiscoreData hiscores;

		private Entry(PlayerExamineData data, PlayerHiscoreData hiscores)
		{
			this.data = data;
			this.hiscores = hiscores;
		}

		public PlayerHiscoreData getHiscores()
		{
			return hiscores;
		}
	}
}
