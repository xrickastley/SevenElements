<p align="center">
	<img width="50%" height="50%" src="https://xrickastley.github.io/SevenElements/wiki/header.png" alt="logo + mod name"/> <br> <br>
	<b>Seven Elements</b> is a Minecraft mod that brings Genshin Impact's Elemental Combat System to Minecraft with the goal of staying faithful to the systems that hold it such as the <a href="https://genshin-impact.fandom.com/wiki/Elemental_Gauge_Theory">Elemental Gauge Theory</a> and <a href="https://genshin-impact.fandom.com/wiki/Internal_Cooldown">Internal Cooldown</a> while ensuring a smooth integration within Minecraft.

</p>

<h2 align="center">Welcome to the Seven Elements Repository!</h2>

This is the GitHub monorepo for the Seven Elements mod.

Download the mod from [Modrinth](https://modrinth.com/mod/seven-elements) or [CurseForge](https://www.curseforge.com/minecraft/mc-mods/seven-elements)!

Wanna get started? You can visit the [wiki](https://xrickastley.github.io/SevenElements/wiki/)! You might just find what you need there. Alternatively, you may also visit the mod's [javadoc](https://xrickastley.github.io/SevenElements/javadoc/)!

Wanna report a bug? You can use GitHub's [issue tracker](https://github.com/xrickastley/SevenElements/issues)! Make sure to search for existing issues first, I don't really wanna run into duplicate issues. It would also be really helpful if you can provide:
- The mods that you were using,
- Your Minecraft version,
- The version of Seven Elements you were using,
- What should happen, and what happened instead. (Screenshots are really useful here!)
- A client and/or server log. Don't forget to add a label! It helps me classify your issue more easily.

Seven Elements also accept implementation issues! Like standard bugs, you can use GitHub's [issue tracker](https://github.com/xrickastley/SevenElements/issues) to report these issues, and make sure to search for existing issues first. However, these issues also have a different specific format than standard bugs. For these, please provide:
- Your Minecraft version,
- The version of Seven Elements you were using,
- A YouTube video or link to a *credible* page that shows or explains the behavior of the *feature* in Genshin.
- What was expected to happen in Seven Elements, and what happened instead. (Screenshots are really useful here!)

Wanna improve the mod or create a Pull Request? Go ahead, though *please* ensure that you **agree** to the terms provided in the [LICENSE](https://github.com/xrickastley/SevenElements/blob/1.21-1.21.1/LICENSE.md).

If you wanna contribute to the wiki, the branch for it is [wiki](https://github.com/xrickastley/SevenElements/tree/wiki)!

<hr>

This branch exists in the repository as an **intermediary** branch between 1.21.11 and 26.1 (hence 1.21.11-intermediary-26.1), due to the fact that 26.1 now brings the deobfuscation of Minecraft, and with it, the removal of Yarn mappings.

The main development branch for Seven Elements, which is `dev/1.21-1.21.1`, will likely remain on Yarn for the foreseeable future, which I've decided for some reasons:
1. **Experience**: I've been using Yarn mappings to create mods for Minecraft since around June of 2023, which, given the time, has allowed me to get used to its naming conventions and structure, that which Mojmap violates at times (e.g. `getGameTimeDeltaPartialTick` over Yarn's `getTickDelta`, `createUntrusted` over Yarn's `ofValidated`, the *somewhat confusing* Mojang method mappings of `HolderLookup.Provider` compared to Yarn mappings, etc.)
2. **Licensing**: Technically speaking, versions below 1.21.11 are still obfuscated, hence, using Mojmap for these likely means that the previous stricter licensing terms still apply, which I'd rather not deal with the semantics of, and
3. **Stability**: Yarn mappings are usually more stable across versions, allowing me to port to multiple versions easier and faster.

This intermediary branch takes the process of remapping the 1.21.11 build of Seven Elements from Yarn to Mojmap, which can then be merged into the 26.1 branch with Mojmap applied.

This also does **not** guarantee Yarn mappings purely on the lower versions, they may eventually be ported to Mojmap when the time comes™, but for now and the forseeable future, that time is not now.

<hr>

<p align="center">
	<b>© All rights reserved by HoYoverse. Other properties belong to their respective owners.</b>
</p>
<p align="center">
	<b>THIS PROJECT IS NOT AFFILIATED WITH NEITHER HOYOVERSE NOR GENSHIN IMPACT.</b>
</p>
<p align="center">
	<b>Copyright © 2025 xrickastley (_xRickAstley). All Rights Reserved.</b>
</p>

### Special thanks to:
- YaBoiYin (yin_n_yang @ Discord) - Entity Models
- [LW-Arqiu1shz](https://github.com/LW-Arqiu1shz) - ZH-CN localization
- [rainfall1717](https://github.com/rainfall1717) - Item Textures and Entity Models