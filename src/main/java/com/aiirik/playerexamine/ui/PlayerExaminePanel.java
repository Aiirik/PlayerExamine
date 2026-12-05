package com.aiirik.playerexamine.ui;

import com.aiirik.playerexamine.PlayerExaminePlugin;
import com.aiirik.playerexamine.model.PlayerExamineData;
import com.aiirik.playerexamine.model.PlayerExamineData.EquipmentEntry;
import com.aiirik.playerexamine.overlay.PlayerExamineOverlay;
import com.aiirik.playerexamine.overlay.PlayerExamineOverlay.OverlayTab;
import com.aiirik.playerexamine.overlay.PlayerExamineOverlay.PanelFrame;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JToolTip;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.util.LinkBrowser;

public final class PlayerExaminePanel extends PluginPanel
{
	private static final String EMPTY_TEXT = "<html><center>Examine yourself or move a<br>player examine here.</center></html>";
	private static final String LOGIN_TEXT = "Log in to examine players.";
	private final PlayerExaminePlugin plugin;
	private final PlayerExamineOverlay overlay;
	private final ClientThread clientThread;
	private final JButton clearButton = new JButton("Clear");
	private final JButton examineSelfButton = new JButton("Examine self");
	private final JButton historyButton = new JButton("History");
	private final JPopupMenu historyMenu = new JPopupMenu();
	private final InspectionLabel inspectionLabel = new InspectionLabel();
	private final JScrollPane scrollPane = new JScrollPane();
	private PanelFrame frame;
	private List<PlayerExamineData> historyEntries = List.of();
	private boolean refreshQueued;
	private boolean refreshAgain;

	public PlayerExaminePanel(PlayerExaminePlugin plugin, PlayerExamineOverlay overlay, ClientThread clientThread)
	{
		super(false);
		this.plugin = plugin;
		this.overlay = overlay;
		this.clientThread = clientThread;
		setBackground(ColorScheme.DARK_GRAY_COLOR);
		setBorder(BorderFactory.createEmptyBorder(BORDER_OFFSET, BORDER_OFFSET, BORDER_OFFSET, BORDER_OFFSET));
		setLayout(new BorderLayout(0, BORDER_OFFSET));

		clearButton.setEnabled(false);
		clearButton.addActionListener(event -> plugin.clearInspector());
		examineSelfButton.setEnabled(plugin.canExamineSelf());
		examineSelfButton.addActionListener(event -> plugin.examineSelfInPanel());
		JPanel actions = new JPanel(new GridLayout(1, 2, BORDER_OFFSET, 0));
		actions.setOpaque(false);
		actions.add(clearButton);
		actions.add(examineSelfButton);
		add(actions, BorderLayout.NORTH);

		JPanel content = new JPanel(new BorderLayout());
		content.setOpaque(false);
		content.add(inspectionLabel, BorderLayout.NORTH);
		scrollPane.setBorder(BorderFactory.createEmptyBorder());
		scrollPane.setOpaque(false);
		scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		scrollPane.setViewportView(content);
		scrollPane.getViewport().setOpaque(false);
		add(scrollPane, BorderLayout.CENTER);

		historyButton.setEnabled(false);
		historyButton.setVisible(plugin.isSidePanelHistoryEnabled());
		historyButton.addActionListener(event -> showHistory());
		add(historyButton, BorderLayout.SOUTH);
	}

	@Override
	public void onActivate()
	{
		SwingUtilities.invokeLater(this::refresh);
	}

	public void refresh()
	{
		PlayerExamineData data = plugin.getPanelData();
		clearButton.setEnabled(data != null);
		examineSelfButton.setEnabled(plugin.canExamineSelf());
		refreshHistory();
		if (data == null)
		{
			setFrame(null);
			inspectionLabel.setText(examineSelfButton.isEnabled() ? EMPTY_TEXT : LOGIN_TEXT);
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

	private void refreshHistory()
	{
		List<PlayerExamineData> entries = plugin.getSidePanelExamineHistory();
		boolean visible = plugin.isSidePanelHistoryEnabled();
		boolean enabled = visible && plugin.canExamineSelf() && !entries.isEmpty();
		historyButton.setVisible(visible);
		historyButton.setEnabled(enabled);
		if (!enabled || !historyEntries.equals(entries))
		{
			historyMenu.setVisible(false);
			historyMenu.removeAll();
			historyEntries = entries;
		}
	}

	private void showHistory()
	{
		refreshHistory();
		if (!historyButton.isEnabled())
		{
			return;
		}
		historyMenu.removeAll();
		for (PlayerExamineData data : historyEntries)
		{
			JMenuItem player = new JMenuItem(data.getName());
			player.addActionListener(event ->
			{
				scrollPane.getViewport().setViewPosition(new Point());
				plugin.openPreviousExamine(data, true);
			});
			historyMenu.add(player);
		}
		historyMenu.show(historyButton, 0, -historyMenu.getPreferredSize().height);
	}

	private void setFrame(PanelFrame frame)
	{
		if (this.frame == frame)
		{
			return;
		}
		boolean changedInspection = this.frame == null || !this.frame.isFor(plugin.getPanelData());
		this.frame = frame;
		inspectionLabel.setIcon(frame == null ? null : new ImageIcon(frame.getImage()));
		if (frame != null)
		{
			inspectionLabel.setText(null);
		}
		if (changedInspection)
		{
			scrollPane.getViewport().setViewPosition(new Point());
		}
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
