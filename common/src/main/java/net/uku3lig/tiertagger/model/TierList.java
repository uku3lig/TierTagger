package net.uku3lig.tiertagger.model;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;

import java.util.List;
import java.util.Map;

public record TierList(String id) {
    public char icon() {
        return switch (this.id) {
            case "mctiers" -> '\uE901';
            case "subtiers" -> '\uE902';
            default -> ' ';
        };
    }

    public String displayName() {
        if (this.icon() == ' ') {
            return this.id;
        } else {
            return this.icon() + " " + this.id;
        }
    }

    public static List<TierList> getAll() {
        Map<Identifier, Resource> resources = Minecraft.getInstance().getResourceManager().listResources("scripts", i -> i.getNamespace().equals("tiertagger"));
        return resources.keySet().stream().map(i -> i.getPath().split("/")[1].replace(".lua", "")).map(TierList::new).toList();
    }
}
