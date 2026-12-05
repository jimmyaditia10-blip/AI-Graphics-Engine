#include <jni.h>
#include <vulkan/vulkan.h>
#include <string>

extern "C" JNIEXPORT jstring JNICALL
Java_com_aigraphics_engine_VulkanProbe_query(JNIEnv* env, jclass) {
    uint32_t version = VK_API_VERSION_1_0;
    auto enumerateVersion = reinterpret_cast<PFN_vkEnumerateInstanceVersion>(vkGetInstanceProcAddr(VK_NULL_HANDLE, "vkEnumerateInstanceVersion"));
    if (enumerateVersion) enumerateVersion(&version);
    VkApplicationInfo app{VK_STRUCTURE_TYPE_APPLICATION_INFO};
    app.pApplicationName = "AI Graphics Engine"; app.apiVersion = version;
    VkInstanceCreateInfo ci{VK_STRUCTURE_TYPE_INSTANCE_CREATE_INFO}; ci.pApplicationInfo = &app;
    VkInstance instance = VK_NULL_HANDLE;
    VkResult created = vkCreateInstance(&ci, nullptr, &instance);
    if (created != VK_SUCCESS) return env->NewStringUTF("Vulkan loader present, instance creation failed");
    uint32_t count = 0; vkEnumeratePhysicalDevices(instance, &count, nullptr);
    bool compute = false;
    if (count) {
        VkPhysicalDevice devices[8]; count = count > 8 ? 8 : count;
        if (vkEnumeratePhysicalDevices(instance, &count, devices) == VK_SUCCESS) {
            for (uint32_t i = 0; i < count; ++i) {
                uint32_t qcount = 0; vkGetPhysicalDeviceQueueFamilyProperties(devices[i], &qcount, nullptr);
                VkQueueFamilyProperties q[16]; qcount = qcount > 16 ? 16 : qcount;
                vkGetPhysicalDeviceQueueFamilyProperties(devices[i], &qcount, q);
                for (uint32_t j = 0; j < qcount; ++j) if (q[j].queueCount && (q[j].queueFlags & VK_QUEUE_COMPUTE_BIT)) compute = true;
            }
        }
    }
    vkDestroyInstance(instance, nullptr);
    std::string result = std::string("Vulkan ") + std::to_string(VK_VERSION_MAJOR(version)) + "." + std::to_string(VK_VERSION_MINOR(version)) + (compute ? " • compute queue available (probe only)" : " • no compute queue detected");
    return env->NewStringUTF(result.c_str());
}
