package net.swofty.type.skyblockgeneric.community.project;

import net.swofty.commons.YamlFileUtils;

import java.io.File;
import java.io.IOException;
import java.util.Map;

/** The projects are read from the server's directory, which is not the one tests run in. */
public final class CityProjectTestRegistry {
    private CityProjectTestRegistry() {
    }

    public static void load() throws IOException {
        CityProjectRegistry.load(YamlFileUtils.loadYaml(new File("../configuration/skyblock/city_projects.yml")));
        CityProjects.setProgress(Map.of());
    }

    public static void unload() {
        CityProjects.setProgress(null);
    }

    public static void release(CityProject project) {
        CityProjects.setProgress(Map.of(project.id(), new CityProjectProgress(project.goal(), Map.of(), 1)));
    }
}
