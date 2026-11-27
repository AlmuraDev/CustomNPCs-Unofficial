package noppes.npcs.client.util;

import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;

/**
 * 26.3 input event objects from 1.20's loose arguments. The mod's GUIs keep 1.20's
 * {@code mouseClicked(x, y, button)} style methods; their base classes bridge the 26.3 events to them and back.
 */
public final class InputCompat {

   /** Modifier keys of the event being handled, for 1.20 calls that carry none. */
   private static int modifiers = 0;

   private InputCompat() { }

   public static void modifiers(int mods) { modifiers = mods; }

   /** 1.20 MouseHandler activeButton: the held mouse button (1.20 numbering), or -1. */
   public static int activeButton() {
      MouseButtonInfo info = ((noppes.npcs.mixin.client.IMouseHandlerMixin) net.minecraft.client.Minecraft.getInstance().mouseHandler).getActiveButtonInfo();
      return info == null ? -1 : legacyButton(info.button());
   }

   public static int modifiers() { return modifiers; }

   /**
    * 26.3 numbers mouse buttons the SDL way (left 1, middle 2, right 3, extras 4+); 1.20 used GLFW's (left 0, right 1,
    * middle 2, extras 3+). The mod's GUIs and scripts keep the 1.20 numbers: convert 26.3 buttons on the way in...
    */
   public static int legacyButton(int button) {
      return switch (button) {
         case 1 -> 0;
         case 2 -> 2;
         case 3 -> 1;
         default -> button >= 4 ? button - 1 : -1;
      };
   }

   /** ...and back to 26.3 numbers on the way out. */
   public static int sdlButton(int legacy) {
      return switch (legacy) {
         case 0 -> 1;
         case 1 -> 3;
         case 2 -> 2;
         default -> legacy >= 3 ? legacy + 1 : legacy;
      };
   }

   /** A 26.3 mouse event for a 1.20-numbered button. */
   public static MouseButtonEvent mouse(double x, double y, int button) {
      return new MouseButtonEvent(x, y, new MouseButtonInfo(sdlButton(button), modifiers));
   }

   public static KeyEvent key(int key, int scanCode, int mods) { return new KeyEvent(key, scanCode, mods); }

   public static CharacterEvent character(char c, int mods) { return new CharacterEvent(c); }

   /** 1.20 Screen.isSelectAll/isCopy/isPaste/isCut(keyCode), with the modifiers of the key being handled. */
   public static boolean isSelectAll(int keyCode) { return new KeyEvent(keyCode, 0, modifiers).isSelectAll(); }

   public static boolean isCopy(int keyCode) { return new KeyEvent(keyCode, 0, modifiers).isCopy(); }

   public static boolean isPaste(int keyCode) { return new KeyEvent(keyCode, 0, modifiers).isPaste(); }

   public static boolean isCut(int keyCode) { return new KeyEvent(keyCode, 0, modifiers).isCut(); }

   /** 1.20 charTyped took a char; 26.3 gives a code point (supplementary ones have no 1.20 char). */
   public static char toChar(CharacterEvent event) {
      int cp = event.codepoint();
      return Character.isBmpCodePoint(cp) ? (char) cp : '�';
   }

}
