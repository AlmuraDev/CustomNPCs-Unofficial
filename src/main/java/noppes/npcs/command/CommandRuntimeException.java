package noppes.npcs.command;

import net.minecraft.network.chat.Component;

/** 1.20's net.minecraft.commands.CommandRuntimeException (gone in 26.3): a command failure with a message. */
public class CommandRuntimeException extends RuntimeException {

   private final Component component;

   public CommandRuntimeException(Component component) {
      super(component.getString());
      this.component = component;
   }

   public Component getComponent() { return component; }

}
