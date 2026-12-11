package micheal65536.fountain.utils.entities;

import com.github.steveice10.mc.protocol.data.game.entity.metadata.EntityMetadata;
import com.github.steveice10.mc.protocol.data.game.entity.metadata.MetadataType;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public class MobJavaEntityInstance<T extends MobBedrockEntityInstance> extends LivingJavaEntityInstance<T>
{
	private static final float THREAT_DISTANCE = 16.0f;

	private static final Set<String> HOSTILE_MOBS = Set.of(
			"minecraft:zombie",
			"minecraft:skeleton",
			"minecraft:creeper",
			"minecraft:spider",
			"minecraft:witch",
			"genoa:bone_spider",
			"genoa:viler_witch",
			"genoa:lobber_zombie",
			"genoa:bouldering_zombie",
			"genoa:tropical_slime",
			"genoa:genoa_slime",
			"genoa:genoa_slime_half",
			"genoa:genoa_slime_quarter"
	);

	private static final Set<String> NEUTRAL_MOBS = Set.of(
			"minecraft:polar_bear",
			"genoa:skeleton_wolf",
			"genoa:furnace_golem",
			"genoa:horned_sheep"
	);

	public MobJavaEntityInstance(@NotNull String bedrockEntityIdentifier, @NotNull T bedrockEntityInstance)
	{
		super(bedrockEntityIdentifier, bedrockEntityInstance);
		if (HOSTILE_MOBS.contains(bedrockEntityIdentifier) || NEUTRAL_MOBS.contains(bedrockEntityIdentifier))
		{
			bedrockEntityInstance.threatDistance = THREAT_DISTANCE;
			bedrockEntityInstance.threatOnlyWhenAggressive = NEUTRAL_MOBS.contains(bedrockEntityIdentifier);
		}
	}

	@Override
	protected void onMetadataFieldChanged(@NotNull EntityMetadata<?, ? extends MetadataType<?>> metadata)
	{
		super.onMetadataFieldChanged(metadata);
		getMetadataField(metadata, 15, MetadataType.BYTE, value ->
		{
			this.bedrockEntityInstance.ai = !((value & 0x01) != 0);
			this.bedrockEntityInstance.aggressive = (value & 0x04) != 0;
		});
	}
}