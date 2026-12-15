package micheal65536.fountain.utils.entities;

import com.github.steveice10.mc.protocol.data.game.entity.metadata.EntityMetadata;
import com.github.steveice10.mc.protocol.data.game.entity.metadata.MetadataType;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashMap;
import java.util.Map;

public class HornedSheepJavaEntityInstance<T extends HornedSheepBedrockEntityInstance> extends SheepJavaEntityInstance<T>
{
	private static final int PREPARING = 1;
	private static final int CHARGING = 2;

	private boolean added = false;
	private int ramState = 0;
	private int sentRamState = 0;

	public HornedSheepJavaEntityInstance(@NotNull String bedrockEntityIdentifier, @NotNull T bedrockEntityInstance)
	{
		super(bedrockEntityIdentifier, bedrockEntityInstance);
	}

	@Override
	protected void onAdded()
	{
		super.onAdded();
		this.added = true;
		this.sentRamState = 0;
		this.sendRamVariables();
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
		getMetadataField(metadata, 18, MetadataType.BYTE, value ->
		{
			this.ramState = value;
		});
	}

	@Override
	protected void afterMetadataBatchChange()
	{
		super.afterMetadataBatchChange();
		if (this.added)
		{
			this.sendRamVariables();
		}
	}

	private void sendRamVariables()
	{
		if (this.ramState == this.sentRamState)
		{
			return;
		}
		// both in one packet, the client goes from preparing to charging only when it sees them flip together
		Map<String, Float> variables = new LinkedHashMap<>();
		variables.put("variable.prepare_ram", this.ramState == PREPARING ? 1.0f : 0.0f);
		variables.put("variable.ramming", this.ramState == CHARGING ? 1.0f : 0.0f);
		this.sentRamState = this.ramState;
		this.bedrockEntityInstance.sendMolangVariables(variables);
	}
}
