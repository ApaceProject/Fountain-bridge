package micheal65536.fountain.utils;

import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.EntityDataTypeMap;
import org.cloudburstmc.protocol.bedrock.codec.v425_genoa.BedrockCodecHelper_v425_Genoa;
import org.cloudburstmc.protocol.bedrock.codec.v425_genoa.Bedrock_v425_Genoa;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataFormat;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataType;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.transformer.FlagTransformer;
import org.cloudburstmc.protocol.common.util.TypeMap;
import org.jetbrains.annotations.NotNull;

public final class GenoaEntityData extends Bedrock_v425_Genoa
{
	public static final EntityDataType<Float> THREAT_DISTANCE = new EntityDataType<>(Float.class, "THREAT_DISTANCE");

	public static final EntityFlag MUDDY = EntityFlag.STALKING;
	public static final EntityFlag AGGRESSIVE_INDICATOR = EntityFlag.SEARCHING;

	private static final TypeMap<EntityFlag> GENOA_ENTITY_FLAGS = ENTITY_FLAGS.toBuilder().insert(89, MUDDY).insert(93, AGGRESSIVE_INDICATOR).build();

	private static final EntityDataTypeMap GENOA_ENTITY_DATA = ENTITY_DATA.toBuilder()
			.replace(THREAT_DISTANCE, 106, EntityDataFormat.FLOAT)
			.update(EntityDataTypes.FLAGS, new FlagTransformer(GENOA_ENTITY_FLAGS, 0))
			.remove(91)
			.replace(EntityDataTypes.FLAGS_2, 92, EntityDataFormat.LONG, new FlagTransformer(GENOA_ENTITY_FLAGS, 1))
			.remove(53)
			.remove(54)
			.remove(55)
			.insert(EntityDataTypes.WIDTH, 54, EntityDataFormat.FLOAT)
			.insert(EntityDataTypes.HEIGHT, 55, EntityDataFormat.FLOAT)
			.insert(EntityDataTypes.FUSE_TIME, 56, EntityDataFormat.INT)
			.build();

	@NotNull
	public static BedrockCodecHelper createHelper()
	{
		return new BedrockCodecHelper_v425_Genoa(GENOA_ENTITY_DATA, GAME_RULE_TYPES);
	}

	private GenoaEntityData()
	{
	}
}
