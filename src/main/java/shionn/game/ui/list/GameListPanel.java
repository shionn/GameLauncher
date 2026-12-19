package shionn.game.ui.list;

import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Point;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import shionn.game.games.Engine;
import shionn.game.games.Game;

public class GameListPanel extends JPanel {
	private static final long serialVersionUID = -5274587669308226777L;

	public GameListPanel(Engine engine) {
		// buildWithGrid(engine);
		buildWithGridMapLayout(engine);
		setFocusable(true);
		requestFocusInWindow();
		addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				char key = e.getKeyChar();
				if (Character.isLetter(key)) {
					char letter = Character.toUpperCase(key);
					scrollToLetter(Character.toString(letter));
				}
			}
		});
	}

	private void buildWithGridMapLayout(Engine engine) {
		GridBagLayout layout = new GridBagLayout();
		setLayout(layout);

		int x = 0;
		int y = 0;

		JLabel label = null;

		for (Game game : engine.getGames()) {
			if (label == null || !label.getText().equals(game.getLetter())) {
				if (x != 0) {
					x = 0;
					y++;
				}
				GridBagConstraints gbc = new GridBagConstraints();
				gbc.weightx = 1.0;
				gbc.gridx = x;
				gbc.gridy = y;
				gbc.gridwidth = GridBagConstraints.REMAINDER;
				gbc.fill = GridBagConstraints.HORIZONTAL;
				gbc.anchor = GridBagConstraints.WEST;
				gbc.insets = new Insets(5, 50, 0, 10);

				label = new JLabel(game.getLetter(), SwingConstants.LEFT);
				label.setFont(label.getFont().deriveFont(Font.BOLD, 24));
				add(label, gbc);
				y++;

				JSeparator separator = new JSeparator(SwingConstants.HORIZONTAL);
				gbc.gridy = y;
				gbc.insets = new Insets(0, 10, 5, 10);
				add(separator, gbc);
				y++;

			}

			GridBagConstraints gbc = new GridBagConstraints();
			gbc.weightx = 1.0;
			gbc.gridx = x;
			gbc.gridy = y;
			gbc.fill = GridBagConstraints.HORIZONTAL;
			gbc.insets = new Insets(5, 10, 5, 10);

			add(new GameThumbnailPanel(engine, game), gbc);
			if (x++ >= 4) {
				x = 0;
				y++;
			}

		}

		addComponentListener(new ComponentAdapter() {
			@Override
			public void componentResized(ComponentEvent e) {
				reorganize();
			}
		});
	}

	private void reorganize() {
		int colCount = Math.max(1, getWidth() / 300);
		int x = 0;
		int y = 0;
		GridBagLayout layout = (GridBagLayout) getLayout();
		for (Component component : getComponents()) {
			GridBagConstraints constraints = layout.getConstraints(component);
			if (component instanceof GameThumbnailPanel thumbnail && thumbnail.isVisible()) {
				constraints.gridx = x;
				constraints.gridy = y;
				layout.setConstraints(thumbnail, constraints);
				if (++x >= colCount) {
					x = 0;
					y++;
				}
			} else if (component instanceof JLabel label) {
				if (x != 0) {
					x = 0;
					y++;
				}
				constraints.gridx = x;
				constraints.gridy = y;
				layout.setConstraints(label, constraints);
				y++;
			} else if (component instanceof JSeparator separator) {
				if (x != 0) {
					x = 0;
					y++;
				}
				constraints.gridx = x;
				constraints.gridy = y;
				layout.setConstraints(separator, constraints);
				y++;
			}
		}
		revalidate();
		repaint();
	}

	private void scrollToLetter(String letter) {
		for (Component comp : getComponents()) {
			if (comp instanceof JLabel label && label.getText().equals(letter)) {
				JScrollPane scrollPane = (JScrollPane) getParent().getParent();
				Component view = scrollPane.getViewport().getView();
				Point pt = SwingUtilities.convertPoint(label.getParent(), label.getLocation(), view);
				pt.y = Math.min(pt.y, Math.max(0, view.getHeight() - scrollPane.getViewport().getHeight()));
				scrollPane.getViewport().setViewPosition(pt);
				revalidate();
				repaint();
			}
		}

	}

}
