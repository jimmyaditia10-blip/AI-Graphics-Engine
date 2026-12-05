package com.aigraphics.engine;
public final class VulkanProbe {
    static { System.loadLibrary("aige_vulkan_probe"); }
    private VulkanProbe() {}
    public static native String query();
}
