## Requirements
- **Minecraft Java Edition 1.21.5** (MUST OWN)
- **Apache Maven 3.9.9** (tested in this version, likely works fine in other versions, however)
- **Java 22.0.1** (WILL NOT WORK WITH OLDER VERSIONS)

# SurvivalHard Minecraft Java Plugin
- The important java plugin files are in \src\main\java\SurvivalHard\
Spigot docs: https://hub.spigotmc.org/javadocs/bukkit/
Paper docs (shouldn't be needed, just in case): https://docs.papermc.io/paper/

# Plugin Overview (last update 7/08)
SurvivalHard is a progression-based Minecraft plugin that enhances the survival experience with:
- **Dynamic Difficulty System**: Mobs scale with player skill levels
- **Skill Progression**: Multiple skills that affect gameplay mechanics
- **Custom Items**: Tools, weapons, consumables, and armor with unique properties
- **Mana System**: Special abilities like double jump
- **Custom Events**: Natural events like meteor showers
- **Custom Armor**: Uses custom stats instead of vanilla defense

# Custom In Game Commands **IMPORTANT**
- To give yourself a custom item -> /givecustom <player> <item_name (see 'commands/GiveCommand.java')> <amount> 
	- eg '/givecustom Steve grapplinghook 1'
- see src\main\resources\plugin.yml for in game commands
- To open the main gui -> /hardmode
- To set player skill xp or level ->  /skillxp <player> <skill> <xp|level> <amount>
- To set the difficulty, use /difficulty <player> <level (1 - 7)>
- To trigger an event use "/eventcustom <event-name>

# Server Setup
- The first time you set up the server, there will only be three files: "server.jar", "eula.txt", and "run.bat"
- Edit the eula from `eula=false` to `eula=true`

# Testing the Plugin (SCRIPT USES MAVEN TO COMPILE)
- Option One: Start the server
	- use `.\build.ps1 -start` to start the server

- Option Two: Reload the plugin ingame (server is already started)
	- use `.\build.p1` and then ingame type "/reload" and then "/reload confirm"
	- IMPORTANT: RELOADING CAN CAUSE ERRORS THAT WOULDN'T NORMALLY HAPPEN, MOSTLY USE FOR SIMPLE DEBUGGING
	- IF SOMETHING SERVER SIDE DOESN'T MAKE SENSE WITH RESPECT TO THE CODE, RESTART THE SERVER AND TEST AGAIN
	
- Each project (sonnet, da, etc) must have its own server folder and instance
- If you are testing major changes in the code (defining new classes, methods, etc), I would recomend restarting the server, instead of reloading the plugin ingame.

# Connecting to the server
- Open minecraft 1.21.5 
- Go to multiplayer and add a server 
- Set the name as anything you'd like
- Set the Server Address to be `localhost`
- Join server
- Type `op <your_mc_username>` into the terminal where the server is running (this will give your player all admin permissions on the server i.e. creative mode/commands)
- Close the server by typing "stop" into the terminal or just close it out


