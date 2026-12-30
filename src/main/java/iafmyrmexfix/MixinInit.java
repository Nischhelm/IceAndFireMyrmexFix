package iafmyrmexfix;

import fermiumbooter.FermiumRegistryAPI;
import fermiumbooter.annotations.MixinConfig;

@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class MixinInit {
    static {
        FermiumRegistryAPI.enqueueMixin("mixins.iafmyrmexfix.json");
    }
}
