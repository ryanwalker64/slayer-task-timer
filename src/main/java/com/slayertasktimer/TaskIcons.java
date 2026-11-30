/*
 * Copyright (c) 2017, Tyler <https://github.com/tylerthardy>
 * Copyright (c) 2018, Shaun Dreclin <shaundreclin@gmail.com>
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 * ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.slayertasktimer;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.runelite.api.gameval.ItemID;

/**
 * Slayer task name to icon item, taken from the task list in RuneLite's
 * built-in Slayer plugin so the info box shows the same picture.
 */
final class TaskIcons
{
	private static final Map<String, Integer> ICONS = new HashMap<>();

	static
	{
		put("Aberrant spectres", ItemID.SLAYERGUIDE_ABERRANTSPECTER);
		put("Abyssal demons", ItemID.SLAYERGUIDE_ABYSSALDEMON);
		put("The Abyssal Sire", ItemID.ABYSSALSIRE_PET);
		put("The Alchemical Hydra", ItemID.HYDRAPET);
		put("Ankou", ItemID.ANKOU_HEAD);
		put("Aquanites", ItemID.SLAYERGUIDE_AQUANITE);
		put("Araxxor", ItemID.ARAXXORPET);
		put("Araxytes", ItemID.POH_ARAXYTE_HEAD);
		put("Aviansies", ItemID.ARCEUUS_CORPSE_AVIANSIE_INITIAL);
		put("Bandits", ItemID.PICKPOCKET_GUIDE_DESERT_BANDIT);
		put("Banshees", ItemID.SLAYERGUIDE_BANSHEE);
		put("Barrows Brothers", ItemID.BARROWS_KARIL_HEAD);
		put("Basilisks", ItemID.SLAYERGUIDE_BASILISK);
		put("Bats", ItemID.RAIDS_BAT2_COOKED);
		put("Bears", ItemID.ARCEUUS_CORPSE_BEAR_INITIAL);
		put("Birds", ItemID.FEATHER);
		put("Black demons", ItemID.BLACK_DEMON_MASK);
		put("Black dragons", ItemID.DRAGONMASK_BLACK);
		put("Black Knights", ItemID.BLACK_FULL_HELM);
		put("Bloodveld", ItemID.SLAYERGUIDE_BLOODVELD);
		put("Blue dragons", ItemID.DRAGONMASK_BLUE);
		put("Brine rats", ItemID.OLAF2_BRINE_RAT_INV);
		put("Callisto", ItemID.CALLISTO_PET);
		put("Catablepon", ItemID.SOS_HALF_SKULL2);
		put("Cave bugs", ItemID.SWAMP_CAVE_BUG);
		put("Cave crawlers", ItemID.SLAYERGUIDE_CAVECRAWLER);
		put("Cave horrors", ItemID.SLAYERGUIDE_HARMLESS_CAVE_HORROR);
		put("Cave kraken", ItemID.CERT_EADGAR_FADE_TO_BLACK_INV);
		put("Cave slimes", ItemID.SWAMP_CAVE_SLIME);
		put("Cerberus", ItemID.HELL_PET);
		put("Chaos druids", ItemID.ELDERCHAOS_HOOD);
		put("The Chaos Elemental", ItemID.CHAOSELEPET);
		put("The Chaos Fanatic", ItemID.STAFF_OF_ZAROS);
		put("Cockatrice", ItemID.SLAYERGUIDE_COCKATRICE);
		put("Cows", ItemID.COW_MASK);
		put("Crabs", ItemID.HUNDRED_PIRATE_CRAB_SHELL_GAUNTLET);
		put("Crawling hands", ItemID.SLAYERGUIDE_CRAWLINGHAND);
		put("Crazy Archaeologists", ItemID.FEDORA);
		put("Crocodiles", ItemID.GREEN_SALAMANDER);
		put("Custodian Stalkers", ItemID.SLAYERGUIDE_CUSTODIAN_STALKER_MATURE);
		put("Dagannoth", ItemID.POH_DAGGANOTH);
		put("Dagannoth Kings", ItemID.PRIMEPET);
		put("Dark beasts", ItemID.SLAYERGUIDE_DARK_BEAST);
		put("Dark warriors", ItemID.BLACK_MED_HELM);
		put("Deranged Archaeologist", ItemID.FOSSIL_SWAMP_DIARY);
		put("Dogs", ItemID.POH_GUARD_DOG);
		put("Drakes", ItemID.SLAYERGUIDE_DRAKE);
		put("Duke Sucellus", ItemID.DUKESUCELLUSPET);
		put("Dust devils", ItemID.SLAYERGUIDE_DUSTDEVIL);
		put("Dwarves", ItemID.GRIM_WEAR_HELMET);
		put("Earth warriors", ItemID.BRONZE_FULL_HELM_TRIM);
		put("Elves", ItemID.PICKPOCKET_GUIDE_WOODELF);
		put("Ents", ItemID.POH_TREE_2);
		put("Fever spiders", ItemID.SLAYERGUIDE_FEVER_SPIDER);
		put("Fire giants", ItemID.RTBRANDAPET);
		put("Fleshcrawlers", ItemID.ARCEUUS_CORPSE_SCORPION_INITIAL);
		put("Fossil island wyverns", ItemID.SLAYERGUIDE_FOSSILWYVERN);
		put("Frost dragons", ItemID.FROST_DRAGON_BONES);
		put("Gargoyles", ItemID.SLAYERGUIDE_GARGOYLE);
		put("General Graardor", ItemID.BANDOSPET);
		put("Ghosts", ItemID.AMULET_OF_GHOSTSPEAK);
		put("Ghouls", ItemID.TRICK_OR_TREAT_HEAD);
		put("The Giant Mole", ItemID.MOLEPET);
		put("Goblins", ItemID.ARCEUUS_CORPSE_GOBLIN_INITIAL);
		put("Greater demons", ItemID.GREATER_DEMON_MASK);
		put("Green dragons", ItemID.DRAGONMASK_GREEN);
		put("The Grotesque Guardians", ItemID.DUSKPET);
		put("Gryphons", ItemID.SLAYERGUIDE_GRYPHON);
		put("Harpie bug swarms", ItemID.SLAYERGUIDE_SWARM);
		put("Hellhounds", ItemID.POH_HELLHOUND);
		put("Hill giants", ItemID.ARCEUUS_CORPSE_GIANT_INITIAL);
		put("Hobgoblins", ItemID.POH_HOBGOBLIN);
		put("Hydras", ItemID.SLAYERGUIDE_HYDRA);
		put("Icefiends", ItemID.FD_ICEDIAMOND);
		put("Ice giants", ItemID.RTELDRICPET);
		put("Ice warriors", ItemID.MITHRIL_FULL_HELM_TRIM);
		put("Infernal mages", ItemID.SLAYERGUIDE_INFERNALMAGE);
		put("TzTok-Jad", ItemID.JAD_PET);
		put("Jellies", ItemID.SLAYERGUIDE_JELLY);
		put("Jungle horrors", ItemID.ARCEUUS_CORPSE_HORROR_INITIAL);
		put("Kalphites", ItemID.POH_KALPHITE_SOLDIER);
		put("The Kalphite Queen", ItemID.KQPET_WALKING);
		put("Killerwatts", ItemID.SLAYERGUIDE_KILLERWATT);
		put("The King Black Dragon", ItemID.KBDPET);
		put("The Cave Kraken Boss", ItemID.KRAKENPET);
		put("Kree'arra", ItemID.ARMADYLPET);
		put("K'ril Tsutsaroth", ItemID.ZAMORAKPET);
		put("Kurask", ItemID.SLAYERGUIDE_KURASK);
		put("Lava Dragons", ItemID.LAVA_SCALE);
		put("Lesser demons", ItemID.LESSER_DEMON_MASK);
		put("Lesser Nagua", ItemID.SLAYERGUIDE_LESSER_NAGUA);
		put("Lizardmen", ItemID.LIZARDMAN_FANG);
		put("Lizards", ItemID.SLAYERGUIDE_LIZARD);
		put("The Maggot King", ItemID.MAGGOTKINGPET);
		put("Magic axes", ItemID.IRON_BATTLEAXE);
		put("Mammoths", ItemID.BARBASSAULT_ATT_HORN_01);
		put("Metal dragons", ItemID.POH_STEEL_DRAGON);
		put("Minotaurs", ItemID.ARCEUUS_CORPSE_MINOTAUR_INITIAL);
		put("Mogres", ItemID.SLAYERGUIDE_MOGRE);
		put("Molanisks", ItemID.SLAYERGUIDE_MOLANISK);
		put("Monkeys", ItemID.ARCEUUS_CORPSE_MONKEY_INITIAL);
		put("Moss giants", ItemID.MOSSY_KEY);
		put("Mutated zygomites", ItemID.SLAYER_ZYGOMITE_OBJECT);
		put("Nechryael", ItemID.SLAYERGUIDE_NECHRYAEL);
		put("Ogres", ItemID.ARCEUUS_CORPSE_OGRE_INITIAL);
		put("Otherworldly beings", ItemID.SECRET_GHOST_HAT);
		put("The Phantom Muspah", ItemID.MUSPAHPET);
		put("Pirates", ItemID.BREW_RED_PIRATE_HAT);
		put("Pyrefiends", ItemID.SLAYERGUIDE_PYRFIEND);
		put("Rats", ItemID.RATS_TAIL);
		put("Red dragons", ItemID.POH_DRAGON);
		put("Revenants", ItemID.WILD_CAVE_BRACELET_CHARGED);
		put("Rockslugs", ItemID.SLAYERGUIDE_ROCKSLUG);
		put("Rogues", ItemID.ROGUESDEN_HELM);
		put("Sarachnis", ItemID.SARACHNISPET);
		put("Scabarites", ItemID.NTK_SCARAB_GOLD);
		put("Scorpia", ItemID.SCORPIA_PET);
		put("Scorpions", ItemID.ARCEUUS_CORPSE_SCORPION_INITIAL);
		put("Sea snakes", ItemID.HUNDRED_ILM_SNAKE_CORPSE);
		put("Shades", ItemID.BLACKROBETOP);
		put("Shadow warriors", ItemID.BLACK_FULL_HELM);
		put("The Shellbane Gryphon", ItemID.GRYPHONBOSSPET_ADULT);
		put("Skeletal wyverns", ItemID.SLAYERGUIDE_SKELETALWYVERN);
		put("Skeletons", ItemID.POH_SKELETON_GUARD);
		put("Smoke devils", ItemID.CERT_GUIDE_ICON_DUMMY);
		put("Sourhogs", ItemID.PORCINE_SOURHOG_TROPHY);
		put("Spiders", ItemID.POH_SPIDER);
		put("Spiritual creatures", ItemID.DRAGON_BOOTS);
		put("Suqahs", ItemID.SUQKA_TOOTH);
		put("Terror dogs", ItemID.SLAYERGUIDE_TERRORDOG);
		put("The Leviathan", ItemID.LEVIATHANPET);
		put("The Whisperer", ItemID.WHISPERERPET);
		put("The Thermonuclear Smoke Devil", ItemID.SMOKEPET);
		put("Trolls", ItemID.POH_TROLL);
		put("Turoth", ItemID.SLAYERGUIDE_TUROTH);
		put("Tzhaar", ItemID.ARCEUUS_CORPSE_TZHAAR_INITIAL);
		put("Vampyres", ItemID.STAKE);
		put("Vardorvis", ItemID.VARDORVISPET);
		put("Venators", ItemID.SLAYERGUIDE_VENATOR);
		put("Venenatis", ItemID.VENENATIS_PET);
		put("Vet'ion", ItemID.VETION_PET);
		put("Vorkath", ItemID.VORKATHPET);
		put("Wall beasts", ItemID.SWAMP_WALLBEAST);
		put("Warped Creatures", ItemID.POG_SLAYER_DUMMY_WARPED_TERRORBIRD);
		put("Waterfiends", ItemID.WATER_ORB);
		put("Werewolves", ItemID.DAGGER_WOLFBANE);
		put("Wolves", ItemID.GREY_WOLF_FUR);
		put("Wyrms", ItemID.SLAYERGUIDE_WYRM);
		put("Commander Zilyana", ItemID.SARADOMINPET);
		put("Zombies", ItemID.TRICK_OR_TREAT_HEAD);
		put("TzKal-Zuk", ItemID.INFERNOPET_ZUK);
		put("Zulrah", ItemID.SNAKEPET);
	}

	private TaskIcons()
	{
	}

	private static void put(String name, int itemId)
	{
		ICONS.put(name.toLowerCase(Locale.ROOT), itemId);
	}

	/** Icon item for a task name, or the enchanted gem if the task is not known. */
	static int forTask(String taskName)
	{
		if (taskName == null)
		{
			return ItemID.SLAYER_GEM;
		}
		return ICONS.getOrDefault(taskName.toLowerCase(Locale.ROOT), ItemID.SLAYER_GEM);
	}
}
