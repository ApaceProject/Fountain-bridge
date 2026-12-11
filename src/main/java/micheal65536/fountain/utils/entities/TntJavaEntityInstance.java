package micheal65536.fountain.utils.entities;

import com.github.steveice10.mc.protocol.data.game.entity.metadata.EntityMetadata;
import com.github.steveice10.mc.protocol.data.game.entity.metadata.MetadataType;
import org.jetbrains.annotations.NotNull;

public class TntJavaEntityInstance extends BaseJavaEntityInstanceWithSingleBedrockEntityInstance<TntBedrockEntityInstance>
{
	public TntJavaEntityInstance()
	{
		super("minecraft:tnt", new TntBedrockEntityInstance());
	}

	@Override
	protected float getBedrockHeightOffset()
	{
		return 0.49f;
	}

	@Override
	protected void onMetadataFieldChanged(@NotNull EntityMetadata<?, ? extends MetadataType<?>> metadata)
	{
		super.onMetadataFieldChanged(metadata);
		getMetadataField(metadata, 8, MetadataType.INT, value ->
		{
			this.bedrockEntityInstance.fuse = value;
		});
	}

	@Override
	protected void onTick()
	{
		if (this.bedrockEntityInstance.fuse > 0)
		{
			this.bedrockEntityInstance.fuse--;
			this.bedrockEntityInstance.sendFuse();
		}
	}
}