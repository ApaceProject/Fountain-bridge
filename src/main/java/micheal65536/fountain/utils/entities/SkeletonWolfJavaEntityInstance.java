package micheal65536.fountain.utils.entities;

import com.github.steveice10.mc.protocol.data.game.entity.metadata.EntityMetadata;
import com.github.steveice10.mc.protocol.data.game.entity.metadata.MetadataType;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class SkeletonWolfJavaEntityInstance<T extends SkeletonWolfBedrockEntityInstance> extends AgeableJavaEntityInstance<T>
{
	private static final int HOWLING = 0x01;
	private static final int ANGRY = 0x02;

	private boolean added = false;
	private boolean howling = false;
	private boolean sentHowling = false;

	public SkeletonWolfJavaEntityInstance(@NotNull String bedrockEntityIdentifier, @NotNull T bedrockEntityInstance)
	{
		super(bedrockEntityIdentifier, bedrockEntityInstance);
	}

	@Override
	protected void onAdded()
	{
		super.onAdded();
		this.added = true;
		this.sentHowling = false;
		this.sendHowl();
	}

	@Override
	protected void onRemoved()
	{
		this.added = false;
		super.onRemoved();
	}

	@Override
	protected void onMetadataFieldChanged(@NotNull EntityMetadata<?, ? extends MetadataType<?>> metadata)
	{
		super.onMetadataFieldChanged(metadata);
		getMetadataField(metadata, 22, MetadataType.BYTE, value ->
		{
			this.howling = (value & HOWLING) != 0;
			this.bedrockEntityInstance.angry = (value & ANGRY) != 0;
		});
	}

	@Override
	protected void afterMetadataBatchChange()
	{
		super.afterMetadataBatchChange();
		if (this.added)
		{
			this.sendHowl();
		}
	}

	private void sendHowl()
	{
		// the client clears variable.is_howling itself when the howl animation ends
		if (this.howling && !this.sentHowling)
		{
			this.bedrockEntityInstance.sendMolangVariables(Map.of("variable.is_howling", 1.0f));
		}
		this.sentHowling = this.howling;
	}
}
