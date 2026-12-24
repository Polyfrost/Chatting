package org.polyfrost.chatting.chat;

//? if >=1.21.11 || =1.8.9 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}

public final class Textures {

    //? if >=1.21.11 {
    public static final Identifier COPY = Identifier.fromNamespaceAndPath("chatting", "copy.png");
    public static final Identifier DELETE = Identifier.fromNamespaceAndPath("chatting", "delete.png");
    public static final Identifier SCREENSHOT = Identifier.fromNamespaceAndPath("chatting", "screenshot.png");
    public static final Identifier SEARCH = Identifier.fromNamespaceAndPath("chatting", "search.png");
    public static final Identifier TRANSLATE = Identifier.fromNamespaceAndPath("chatting", "translate.png");
    public static final Identifier LANGUAGE = Identifier.fromNamespaceAndPath("chatting", "language.png");
    //?} elif > 1.8.9 {
    /*public static final ResourceLocation COPY = ResourceLocation.fromNamespaceAndPath("chatting", "copy.png");
    public static final ResourceLocation DELETE = ResourceLocation.fromNamespaceAndPath("chatting", "delete.png");
    public static final ResourceLocation SCREENSHOT = ResourceLocation.fromNamespaceAndPath("chatting", "screenshot.png");
    public static final ResourceLocation SEARCH = ResourceLocation.fromNamespaceAndPath("chatting", "search.png");
    public static final ResourceLocation TRANSLATE = ResourceLocation.fromNamespaceAndPath("chatting", "translate.png");
    public static final ResourceLocation LANGUAGE = ResourceLocation.fromNamespaceAndPath("chatting", "language.png");
    *///?} else {
    /*public static final Identifier COPY = new Identifier("chatting", "copy.png");
    public static final Identifier DELETE = new Identifier("chatting", "delete.png");
    public static final Identifier SCREENSHOT = new Identifier("chatting", "screenshot.png");
    public static final Identifier SEARCH = new Identifier("chatting", "search.png");
    public static final Identifier TRANSLATE = new Identifier("chatting", "translate.png");
    public static final Identifier LANGUAGE = new Identifier("chatting", "language.png");
    *///?}

    private Textures() {
    }
}
