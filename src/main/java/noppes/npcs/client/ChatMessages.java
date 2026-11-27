package noppes.npcs.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;

import java.awt.*;
import java.util.*;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import noppes.npcs.CustomNpcs;
import noppes.npcs.api.IChatMessages;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.joml.Vector4f;

public class ChatMessages implements IChatMessages {

   protected static final Map<String, ChatMessages> users = new Hashtable<>();
   protected Map<Long, TextBlockClient> messages = new TreeMap<>();
   protected final int boxLength = 46;
   protected String lastMessage = "";
   protected long lastMessageTime = 0L;

   @Override
   public void addMessage(String message, Entity entity) {
      if (!CustomNpcs.EnableChatBubbles) { return; }
      long time = System.currentTimeMillis();
      if (message.equals(lastMessage) && lastMessageTime + 5000L > time) { return; }
      Map<Long, TextBlockClient> newMessages = new TreeMap<>(messages);
      newMessages.put(time, new TextBlockClient(message, boxLength * 4, true, Minecraft.getInstance().player, entity));
      if (newMessages.size() > 3) { newMessages.remove(newMessages.keySet().iterator().next()); }
      messages = newMessages;
      lastMessage = message;
      lastMessageTime = time;
   }

   /**
    * Chat bubbles over an NPC or player. 1.20 drew the bubble as quads in its own render types and the text into the
    * buffers; 26.3 submits text backgrounds (the bubble's pieces) and text, see-through when the viewer is close.
    */
   public void submitMessages(PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera, float textscale, boolean inRange, int lightMapUV, boolean isPlayer) {
      Map<Long, TextBlockClient> messages = getMessages();
      if (!messages.isEmpty()) {
         if (inRange) { render(poseStack, collector, camera, textscale, false, lightMapUV, isPlayer); }
         render(poseStack, collector, camera, textscale, true, lightMapUV, isPlayer);
      }
   }

   public void render(PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera, float textScale, boolean depth, int lightMapUV, boolean isPlayer) {
      Font font = Minecraft.getInstance().font;
      float var14 = 0.02666667F;
      int size = 0;
      TextBlockClient block;
      for(Iterator<TextBlockClient> var10 = messages.values().iterator(); var10.hasNext(); size += block.lines.size()) { block = var10.next(); }
      float scale = 0.5F;
      int textYSize = (int)((float)(size * 9) * scale);
      DisplayMode mode = !depth ? DisplayMode.SEE_THROUGH : DisplayMode.NORMAL;
      poseStack.pushPose();
      poseStack.translate(0.0F, (float)textYSize * var14, 0.0F);
      poseStack.scale(textScale, textScale, textScale);
      poseStack.rotate(camera.orientation);
      poseStack.scale(-var14, -var14, var14);

      Color[] cs = isPlayer ? CustomNpcs.ChatPlayerColors : CustomNpcs.ChatNpcColors;
      int color = (cs[0].getRGB() & 0xFFFFFF) | Mth.ceil((depth ? 255.0f : 85.0f)) << 24;
      int border = (cs[1].getRGB() & 0xFFFFFF) | Mth.ceil((depth ? 255.0f : 85.0f)) << 24;
      int place = (cs[2].getRGB() & 0xFFFFFF) | Mth.ceil((depth ? 187.0f : 68.0f)) << 24;

      // calculate max text width
      int w = 0;
      for (TextBlockClient block2 : messages.values()) {
         for (Component chat : block2.lines) {
            int g = font.width(chat) / 3;
            if (g > w) { w = g; }
         }
      }
      if (w > boxLength) { w = boxLength; }
      // place
      drawRect(collector, poseStack, mode, lightMapUV, (float)(-w - 1), -2.0F, (float)(w + 1), (float)(textYSize + 1), place); // main center
      drawRect(collector, poseStack, mode, lightMapUV, (float)(-w - 2), -1.0F, (float)(-w - 1), (float)(textYSize), place); // main left
      drawRect(collector, poseStack, mode, lightMapUV, (float)(w + 1), -1.0F, (float)(w + 2), (float)(textYSize), place); // main right
      drawRect(collector, poseStack, mode, lightMapUV, 0.0F, (float)(textYSize + 1), 3.0F, (float)(textYSize + 4), place); // arrow up
      drawRect(collector, poseStack, mode, lightMapUV, -1.0F, (float)(textYSize + 4), 1.0F, (float)(textYSize + 5), place); // arrow down
      // border
      drawRect(collector, poseStack, mode, lightMapUV, (float)(-w - 1), -3.0F, (float)(w + 1), -2.0F, border); // main up
      drawRect(collector, poseStack, mode, lightMapUV, (float)(-w - 1), (float)(textYSize + 2), -1.0F, (float)(textYSize + 1), border); // main down left
      drawRect(collector, poseStack, mode, lightMapUV, 3.0F, (float)(textYSize + 2), (float)(w + 1), (float)(textYSize + 1), border); // main down right
      drawRect(collector, poseStack, mode, lightMapUV, (float)(-w - 3), -1.0F, (float)(-w - 2), (float)textYSize, border); // main left
      drawRect(collector, poseStack, mode, lightMapUV, (float)(w + 3), -1.0F, (float)(w + 2), (float)textYSize, border); // main right
      drawRect(collector, poseStack, mode, lightMapUV, (float)(-w - 2), -2.0F, (float)(-w - 1), -1.0F, border); // main up left
      drawRect(collector, poseStack, mode, lightMapUV, (float)(w + 2), -2.0F, (float)(w + 1), -1.0F, border); // main up right
      drawRect(collector, poseStack, mode, lightMapUV, (float)(-w - 2), (float)(textYSize + 1), (float)(-w - 1), (float)textYSize, border); // main down left
      drawRect(collector, poseStack, mode, lightMapUV, (float)(w + 2), (float)(textYSize + 1), (float)(w + 1), (float)textYSize, border); // main down right
      drawRect(collector, poseStack, mode, lightMapUV, -1.0F, (float)(textYSize + 1), 0.0F, (float)(textYSize + 4), border); // arrow up left
      drawRect(collector, poseStack, mode, lightMapUV, 3.0F, (float)(textYSize + 1), 4.0F, (float)(textYSize + 3), border); // arrow up right
      drawRect(collector, poseStack, mode, lightMapUV, 2.0F, (float)(textYSize + 3), 3.0F, (float)(textYSize + 4), border); // arrow center right 0
      drawRect(collector, poseStack, mode, lightMapUV, 1.0F, (float)(textYSize + 4), 2.0F, (float)(textYSize + 5), border); // arrow center right 1
      drawRect(collector, poseStack, mode, lightMapUV, -2.0F, (float)(textYSize + 4), -1.0F, (float)(textYSize + 5), border); // arrow down left
      drawRect(collector, poseStack, mode, lightMapUV, -2.0F, (float)(textYSize + 5), 1.0F, (float)(textYSize + 6), border); // arrow down
      // texts, in front of the bubble
      poseStack.translate(0.0F, 0.0F, -0.01F);
      poseStack.scale(scale, scale, scale);
      float index = 0.0f;
      for (TextBlockClient block2 : messages.values()) {
         for (Component chat : block2.lines) {
            collector.submitText(poseStack, (float) -font.width(chat) / 2.0f, index * 9.0f, chat.getVisualOrderText(), false, mode, lightMapUV, color, 0, 0);
            ++index;
         }
      }
      poseStack.popPose();
   }

   /** A piece of the bubble (1.20 drew it as a quad; corners may come in any order). */
   public void drawRect(SubmitNodeCollector collector, PoseStack poseStack, DisplayMode mode, int lightMapUV, float x, float y, float x2, float y2, int color) {
      collector.submitTextBackground(poseStack, Math.min(x, x2), Math.min(y, y2), Math.max(x, x2), Math.max(y, y2), color, mode, lightMapUV);
   }

   @SuppressWarnings("unused")
   public static ChatMessages getChatMessages(String username) {
      if (users.containsKey(username)) { return users.get(username); }
      else {
         ChatMessages chat = new ChatMessages();
         users.put(username, chat);
         return chat;
      }
   }

   private Map<Long, TextBlockClient> getMessages() {
      Map<Long, TextBlockClient> newMessages = new TreeMap<>();
      long time = System.currentTimeMillis();
      for (Map.Entry<Long, TextBlockClient> entry : new ArrayList<>(messages.entrySet())) {
         if (time <= entry.getKey() + Math.max(5000L, entry.getValue().size() * 500L)) { newMessages.put(entry.getKey(), entry.getValue()); }
      }
      return messages = newMessages;
   }

   public boolean hasMessage() { return !messages.isEmpty(); }

}
