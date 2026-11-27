package org.dreeam.leaf.version;

import org.galemc.gale.version.AbstractPaperVersionFetcher;

public class LeafVersionFetcher extends AbstractPaperVersionFetcher {

    public static final String DOWNLOAD_PAGE = "https://discord.gg/cZ92tUYyFp";

    public LeafVersionFetcher() {
        super(
            DOWNLOAD_PAGE,
            "Tezerouil",
            "Forky",
            "Tezerouil",
            "Forky",
            ApiType.GITHUB
        );
    }
}
