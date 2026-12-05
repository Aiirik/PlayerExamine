package com.aiirik.playerexamine.ui;

import com.aiirik.playerexamine.PlayerExaminePlugin;
import com.aiirik.playerexamine.model.PlayerExamineData;
import com.aiirik.playerexamine.model.PlayerExamineData.EquipmentEntry;
import com.aiirik.playerexamine.overlay.PlayerExamineOverlay;
import com.aiirik.playerexamine.overlay.PlayerExamineOverlay.OverlayTab;
import com.aiirik.playerexamine.overlay.PlayerExamineOverlay.PanelFrame;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JToolTip;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.util.LinkBrowser;

public final class PlayerExaminePanel extends PluginPanel
{
	private static final String EMPTY_TEXT = "<html><center>Examine a player and click<br>the overlay arrow.</center></html>";
	private final PlayerExaminePlugin plugin;
	private final PlayerExamineOverlay overlay;
	private final ClientThread clientThread;
	private final InspectionLabel inspectionLabel = new InspectionLabel();
	private PanelFrame frame;
	private boolean refreshQueued;
	private boolean refreshAgain;

	public PlayerExaminePanel(PlayerExaminePlugin plugin, PlayerExamineOverlay overlay, ClientThread clientThread)
	{
		this.plugin = plugin;
		this.overlay = overlay;
		this.clientThread = clientThread;
		setLayout(new BorderLayout());
		add(inspectionLabel, BorderLayout.CENTER);
	}

	@Override
	public void onActivate()
	{
		SwingUtilities.invokeLater(this::refresh);
	}

	public void refresh()
	{
		PlayerExamineData data = plugin.getPanelData();
		if (data == null)
		{
			setFrame(null);
			return;
		}
		if (!isShowing())
		{
			return;
		}
		if (refreshQueued)
		{
			refreshAgain = true;
			return;
		}

		refreshQueued = true;
		clientThread.invokeLater(() ->
		{
			PanelFrame rendered = null;
			try
			{
				if (plugin.getPanelData() == data)
				{
					rendered = overlay.renderPanel(data, PANEL_WIDTH - BORDER_OFFSET * 2);
				}
			}
			finally
			{
				PanelFrame result = rendered;
				SwingUtilities.invokeLater(() ->
				{
					refreshQueued = false;
					if (isShowing() && result != null && result.isFor(plugin.getPanelData()))
					{
						setFrame(result);
					}
					if (refreshAgain)
					{
						refreshAgain = false;
						refresh();
					}
				});
			}
		});
	}

	private void setFrame(PanelFrame frame)
	{
		if (this.frame == frame)
		{
			return;
		}
		this.frame = frame;
		inspectionLabel.setIcon(frame == null ? null : new ImageIcon(frame.getImage()));
		inspectionLabel.setText(frame == null ? EMPTY_TEXT : null);
		if (frame == null)
		{
			inspectionLabel.setCursor(Cursor.getDefaultCursor());
		}
	}

	private final class InspectionLabel extends JLabel
	{
		private InspectionLabel()
		{
			super(EMPTY_TEXT, SwingConstants.CENTER);
			setVerticalAlignment(SwingConstants.TOP);
			setToolTipText("");
			MouseAdapter mouse = new MouseAdapter()
			{
				@Override
				public void mouseClicked(MouseEvent event)
				{
					if (SwingUtilities.isLeftMouseButton(event))
					{
						handleClick(event);
					}
				}

				@Override
				public void mouseMoved(MouseEvent event)
				{
					setCursor(Cursor.getPredefinedCursor(isClickable(event) ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
				}
			};
			addMouseListener(mouse);
			addMouseMotionListener(mouse);
		}

		private boolean isClickable(MouseEvent event)
		{
			if (!hasCurrentFrame())
			{
				return false;
			}
			int x = imageX(event);
			int y = event.getY();
			return frame.isReturnButtonAt(x, y) || frame.getTabAt(x, y) != null || getWikiItem(x, y) != null;
		}

		private void handleClick(MouseEvent event)
		{
			PlayerExamineData data = plugin.getPanelData();
			if (frame == null || !frame.isFor(data))
			{
				return;
			}
			int x = imageX(event);
			int y = event.getY();
			if (frame.isReturnButtonAt(x, y))
			{
				plugin.returnToOverlay(data);
				return;
			}
			OverlayTab tab = frame.getTabAt(x, y);
			if (tab != null)
			{
				overlay.setSelectedTab(tab);
				refresh();
				return;
			}
			EquipmentEntry item = getWikiItem(x, y);
			if (item != null)
			{
				LinkBrowser.browse(overlay.buildWikiUrl(item));
			}
		}

		private EquipmentEntry getWikiItem(int x, int y)
		{
			return plugin.getConfig().openWikiOnItemClick() ? frame.getItemAt(x, y) : null;
		}

		@Override
		public String getToolTipText(MouseEvent event)
		{
			if (!hasCurrentFrame())
			{
				return null;
			}
			String text = frame.getTooltipAt(imageX(event), event.getY());
			if (text == null || text.isEmpty())
			{
				return null;
			}
			// Translate the color and line breaks shared with the canvas tooltip into Swing markup.
			return "<html>" + text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
				.replace("&lt;br&gt;", "<br>")
				.replaceAll("&lt;col=([0-9a-fA-F]{6})&gt;", "<font color=\"#$1\">")
				.replace("&lt;/col&gt;", "</font>") + "</html>";
		}

		@Override
		public JToolTip createToolTip()
		{
			JToolTip tooltip = super.createToolTip();
			if (hasCurrentFrame() && frame.getTooltipBackground() != null)
			{
				tooltip.setBackground(frame.getTooltipBackground());
				tooltip.setBorder(BorderFactory.createCompoundBorder(
					BorderFactory.createLineBorder(frame.getTooltipBorder()),
					BorderFactory.createEmptyBorder(3, 3, 3, 3)));
			}
			return tooltip;
		}

		private boolean hasCurrentFrame()
		{
			return frame != null && frame.isFor(plugin.getPanelData());
		}

		private int imageX(MouseEvent event)
		{
			return event.getX() - (getWidth() - frame.getImage().getWidth()) / 2;
		}
	}
}
