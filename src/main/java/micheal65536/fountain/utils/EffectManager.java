package micheal65536.fountain.utils;

import com.github.steveice10.mc.protocol.data.game.level.event.BreakBlockEventData;
import com.github.steveice10.mc.protocol.data.game.level.event.BreakPotionEventData;
import com.github.steveice10.mc.protocol.data.game.level.event.LevelEventData;
import com.github.steveice10.mc.protocol.data.game.level.particle.Particle;
import com.github.steveice10.mc.protocol.data.game.level.sound.BuiltinSound;
import com.github.steveice10.mc.protocol.data.game.level.sound.Sound;
import org.apache.logging.log4j.LogManager;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.math.vector.Vector4f;
import org.cloudburstmc.protocol.bedrock.data.LevelEvent;
import org.cloudburstmc.protocol.bedrock.data.LevelEventType;
import org.cloudburstmc.protocol.bedrock.data.SoundEvent;
import org.cloudburstmc.protocol.bedrock.packet.ExplodePacket;
import org.cloudburstmc.protocol.bedrock.packet.LevelEventPacket;
import org.cloudburstmc.protocol.bedrock.packet.LevelSoundEventPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlaySoundPacket;
import org.jetbrains.annotations.NotNull;

import micheal65536.fountain.PlayerSession;
import micheal65536.fountain.mappings.DirectSounds;
import micheal65536.fountain.registry.BedrockBlocks;
import micheal65536.fountain.registry.JavaBlocks;

import java.util.List;
import java.util.Map;

// this groups level events, particle events, and sound events together and dispatches each event in the appropriate way for Bedrock
public class EffectManager
{
	private static final Map<String, SoundEvent> BLOCK_SOUND_EVENTS = Map.ofEntries(
			Map.entry("block.wooden_button.click_on", SoundEvent.POWER_ON),
			Map.entry("block.wooden_button.click_off", SoundEvent.POWER_OFF),
			Map.entry("block.stone_button.click_on", SoundEvent.POWER_ON),
			Map.entry("block.stone_button.click_off", SoundEvent.POWER_OFF),
			Map.entry("block.wooden_pressure_plate.click_on", SoundEvent.POWER_ON),
			Map.entry("block.wooden_pressure_plate.click_off", SoundEvent.POWER_OFF),
			Map.entry("block.stone_pressure_plate.click_on", SoundEvent.POWER_ON),
			Map.entry("block.stone_pressure_plate.click_off", SoundEvent.POWER_OFF),
			Map.entry("block.metal_pressure_plate.click_on", SoundEvent.POWER_ON),
			Map.entry("block.metal_pressure_plate.click_off", SoundEvent.POWER_OFF),
			Map.entry("item.shovel.flatten", SoundEvent.ITEM_USE_ON)
	);

	private final PlayerSession playerSession;

	public EffectManager(@NotNull PlayerSession playerSession)
	{
		this.playerSession = playerSession;
	}

	public boolean handleLevelEvent(@NotNull Vector3i position, @NotNull com.github.steveice10.mc.protocol.data.game.level.event.LevelEvent event, @NotNull LevelEventData eventData)
	{
		if (!(event instanceof com.github.steveice10.mc.protocol.data.game.level.event.LevelEventType))
		{
			return false;
		}

		switch ((com.github.steveice10.mc.protocol.data.game.level.event.LevelEventType) event)
		{
			case BREAK_BLOCK ->
			{
				int javaId = ((BreakBlockEventData) eventData).getBlockState();
				JavaBlocks.BedrockMapping bedrockMapping = JavaBlocks.getBedrockMapping(javaId);
				if (bedrockMapping == null)
				{
					LogManager.getLogger().warn("Break block level event for block with no mapping {}", JavaBlocks.getName(javaId));
					return true;
				}
				this.sendLevelEvent(LevelEvent.PARTICLE_DESTROY_BLOCK, bedrockMapping.id, position.toFloat());
				return true;
			}
			case BREAK_SPLASH_POTION, BREAK_SPLASH_POTION2 ->
			{
				if (!(eventData instanceof BreakPotionEventData breakPotionEventData))
				{
					return false;
				}
				Vector3f centre = position.toFloat().add(0.5f, 0.0f, 0.5f);
				this.sendLevelEvent(LevelEvent.PARTICLE_POTION_SPLASH, breakPotionEventData.getPotionId(), centre);
				this.sendPlaySound("random.glass", centre, 1.0f, 1.0f);
				return true;
			}
			default ->
			{
				return false;
			}
		}
	}

	public boolean handleParticleEvent(@NotNull Particle particle, @NotNull Vector3f position, @NotNull Vector4f offset, int amount, boolean longDistance)
	{
		return false;
	}

	public boolean handleSoundEvent(@NotNull Sound sound, @NotNull Vector3f position, float pitch, float volume)
	{
		if (!(sound instanceof BuiltinSound))
		{
			return false;
		}

		String javaName = sound.getName();

		SoundEvent blockSoundEvent = BLOCK_SOUND_EVENTS.get(javaName);
		if (blockSoundEvent != null)
		{
			int bedrockBlockId = this.playerSession.getBedrockBlock(position.floor().toInt());
			if (bedrockBlockId != BedrockBlocks.AIR)
			{
				this.sendSoundEvent(blockSoundEvent, "", bedrockBlockId, position);
			}
			return true;
		}

		String bedrockName = null;
		if (DirectSounds.hasVariantSoundMapping(javaName))
		{
			String entityIdentifier = this.playerSession.getJavaEntityIdentifierNear(position, 1.0f);
			if (entityIdentifier != null)
			{
				bedrockName = DirectSounds.getVariantSoundMapping(javaName, entityIdentifier);
			}
		}
		if (bedrockName == null)
		{
			bedrockName = DirectSounds.getDirectSoundMapping(javaName);
		}
		if (bedrockName == null)
		{
			LogManager.getLogger().warn("No direct sound mapping for {}", javaName);
			return true;
		}
		else if (bedrockName.equals("_ignore"))
		{
			return true;
		}
		else
		{
			this.sendPlaySound(bedrockName, position, pitch, volume);
			return true;
		}
	}

	private void sendLevelEvent(@NotNull LevelEventType levelEventType, int data, @NotNull Vector3f position)
	{
		LevelEventPacket levelEventPacket = new LevelEventPacket();
		levelEventPacket.setType(levelEventType);
		levelEventPacket.setData(data);
		levelEventPacket.setPosition(position);
		this.playerSession.sendBedrockPacket(levelEventPacket);
	}

	private void sendPlaySound(@NotNull String sound, @NotNull Vector3f position, float pitch, float volume)
	{
		PlaySoundPacket playSoundPacket = new PlaySoundPacket();
		playSoundPacket.setSound(sound);
		playSoundPacket.setPosition(position);
		playSoundPacket.setPitch(pitch);
		playSoundPacket.setVolume(volume);
		this.playerSession.sendBedrockPacket(playSoundPacket);
	}

	public void sendItemBreakSound(@NotNull Vector3f position)
	{
		this.sendSoundEvent(SoundEvent.BREAK, "", -1, position);
	}

	public void sendItemPickupSound(@NotNull Vector3f position)
	{
		this.sendPlaySound("item.pickup", position, 1.0f, 1.0f);
	}

	public void sendExplosion(@NotNull Vector3f position, float radius, @NotNull List<Vector3i> blocks)
	{
		ExplodePacket explodePacket = new ExplodePacket();
		explodePacket.setPosition(position);
		explodePacket.setRadius(radius);
		Vector3i origin = position.floor().toInt();
		for (Vector3i block : blocks)
		{
			explodePacket.getRecords().add(block.sub(origin));
		}
		this.playerSession.sendBedrockPacket(explodePacket);
		this.sendSoundEvent(SoundEvent.EXPLODE, "", -1, position);
	}

	public void sendBlockHit(@NotNull Vector3i blockPosition, int bedrockBlockId, int face)
	{
		Vector3f centre = blockPosition.toFloat().add(0.5f, 0.5f, 0.5f);
		this.sendSoundEvent(SoundEvent.HIT, "", bedrockBlockId, centre);
		this.sendLevelEvent(LevelEvent.PARTICLE_CRACK_BLOCK, bedrockBlockId | ((face & 0xFF) << 24), centre);
	}

	private void sendSoundEvent(@NotNull SoundEvent soundEvent, @NotNull String identifier, int extraData, @NotNull Vector3f position)
	{
		LevelSoundEventPacket levelSoundEventPacket = new LevelSoundEventPacket();
		levelSoundEventPacket.setSound(soundEvent);
		levelSoundEventPacket.setIdentifier(identifier);
		levelSoundEventPacket.setExtraData(extraData);
		levelSoundEventPacket.setPosition(position);
		levelSoundEventPacket.setBabySound(false);
		levelSoundEventPacket.setRelativeVolumeDisabled(false);
		this.playerSession.sendBedrockPacket(levelSoundEventPacket);
	}
}