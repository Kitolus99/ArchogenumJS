package dev.obscuria.archogenumjs.kubejs;

import dev.latvian.mods.kubejs.KubeJSPlugin;
import dev.latvian.mods.kubejs.script.BindingsEvent;

public class ArchogenumKubeJSPlugin extends KubeJSPlugin {

    @Override
    public void registerBindings(BindingsEvent event) {
        // 在 KubeJS 的全局作用域中注册 "archogenum" 对象
        event.add("archogenum", ArchogenumBindings.class);
    }
}
