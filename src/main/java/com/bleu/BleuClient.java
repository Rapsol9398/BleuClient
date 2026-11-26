package com.bleu;

import com.bleu.modules.Module;
import com.bleu.modules.Modules;
import com.bleu.settings.NumbSetting;
import com.bleu.settings.Setting;
import net.fabricmc.api.ClientModInitializer;

public class BleuClient implements ClientModInitializer {
	private static Modules modules;
	@Override
	public void onInitializeClient() {
		modules = new Modules();
		modules.init();
	}
	public static Modules getModules() {return modules;}
}
