package com.example.mobileutil.keybind;

import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.Map;

public class KeybindManager {

    public enum InputType {
        KEY,
        MOUSE
    }

    public static class BoundInput {
        public InputType type;
        public int code;

        public BoundInput(InputType type, int code) {
            this.type = type;
            this.code = code;
        }

        public String getDisplayName() {
            if (type == InputType.KEY) {
                InputUtil.Key key = InputUtil.Type.KEYSYM.createFromCode(code);
                return key.getLocalizedText().getString();
            } else {
                return "Mouse " + (code + 1);
            }
        }
    }

    private static final Map<String, BoundInput> bindings = new HashMap<>();
    private static String listeningFeature = null;

    static {
        bindings.put("FULLBRIGHT", new BoundInput(InputType.KEY, GLFW.GLFW_KEY_G));
        bindings.put("XRAY", new BoundInput(InputType.KEY, GLFW.GLFW_KEY_X));
        bindings.put("ZOOM", new BoundInput(InputType.KEY, GLFW.GLFW_KEY_C));
    }

    public static BoundInput getBind(String feature) {
        return bindings.get(feature);
    }

    public static void setBind(String feature, InputType type, int code) {
        bindings.put(feature, new BoundInput(type, code));
    }

    public static void startListening(String feature) {
        listeningFeature = feature;
    }

    public static void stopListening() {
        listeningFeature = null;
    }

    public static boolean isListening() {
        return listeningFeature != null;
    }

    public static String getListeningFeature() {
        return listeningFeature;
    }

    public static boolean handleKeyPress(int keyCode) {
        if (listeningFeature == null) return false;
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            stopListening();
            return true;
        }
        setBind(listeningFeature, InputType.KEY, keyCode);
        stopListening();
        return true;
    }

    public static boolean handleMousePress(int button) {
        if (listeningFeature == null) return false;
        setBind(listeningFeature, InputType.MOUSE, button);
        stopListening();
        return true;
    }

    public static boolean isHeld(long windowHandle, String feature) {
        BoundInput bind = bindings.get(feature);
        if (bind == null) return false;
        if (bind.type == InputType.KEY) {
            return GLFW.glfwGetKey(windowHandle, bind.code) == GLFW.GLFW_PRESS;
        } else {
            return GLFW.glfwGetMouseButton(windowHandle, bind.code) == GLFW.GLFW_PRESS;
        }
    }
}
