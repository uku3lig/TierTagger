package net.uku3lig.tiertagger.lua;

import com.google.gson.JsonElement;
import com.google.gson.reflect.TypeToken;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.uku3lig.tiertagger.TierTagger;
import net.uku3lig.tiertagger.model.GameMode;
import net.uku3lig.tiertagger.model.PlayerInfo;
import org.luaj.vm2.*;
import org.luaj.vm2.compiler.LuaC;
import org.luaj.vm2.lib.PackageLib;
import org.luaj.vm2.lib.TableLib;
import org.luaj.vm2.lib.jse.JseBaseLib;
import org.luaj.vm2.lib.jse.JseMathLib;
import org.luaj.vm2.lib.jse.JseStringLib;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class LuaApi {
    private static LuaValue config = new LuaTable();

    private static Globals makeGlobals() {
        // restrict stdlib to stuff that is properly safe
        Globals globals = new Globals();
        globals.load(new JseBaseLib());
        globals.load(new PackageLib());
        globals.load(new TableLib());
        globals.load(new JseStringLib());
        globals.load(new JseMathLib());
        globals.load(new TTLib());
        LoadState.install(globals);
        LuaC.install(globals);
        return globals;
    }

    public static void loadScript() {
        Map<Identifier, Resource> resources = Minecraft.getInstance().getResourceManager().listResources("scripts", i -> i.getNamespace().equals("tiertagger"));
        Resource r = resources.get(Identifier.fromNamespaceAndPath("tiertagger", "scripts/mctiers.lua"));
        try {
            LuaValue script = makeGlobals().load(r.openAsReader(), "mctiers");
            config = validateConfig(script.call());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    // TODO gracefully handle error
    private static LuaValue validateConfig(LuaValue config) {
        LuaTable root = config.checktable();
        root.get("base_url").checkjstring();
        LuaClosure gamemodes = root.get("gamemodes").checkclosure();
        checkFunction(gamemodes, "gamemodes", 0);
        LuaClosure player = root.get("player").checkclosure();
        checkFunction(player, "player", 1);
        LuaClosure search = root.get("search").checkclosure();
        checkFunction(search, "search", 1);
        return config;
    }

    private static void checkFunction(LuaClosure closure, String name, int numArgs) {
        if (closure.p.numparams != numArgs) {
            throw new LuaError("bad function (%s): expected %d args, got %d".formatted(name, numArgs, closure.p.numparams));
        }
    }

    public static String getBaseUrl() {
        return config.get("base_url").checkjstring();
    }

    public static List<GameMode> getGameModes() {
        LuaValue modes = config.get("gamemodes").call();
        JsonElement json = TTLib.luaToJson(modes);
        return TierTagger.GSON.fromJson(json, new TypeToken<>() {});
    }

    public static PlayerInfo fetchPlayer(UUID uuid) {
        LuaValue player = config.get("player").call(uuid.toString());
        JsonElement json = TTLib.luaToJson(player);
        return TierTagger.GSON.fromJson(json, new TypeToken<>() {});
    }

    public static PlayerInfo searchPlayer(String name) {
        LuaValue player = config.get("search").call(name);
        JsonElement json = TTLib.luaToJson(player);
        return TierTagger.GSON.fromJson(json, new TypeToken<>() {});
    }
}
