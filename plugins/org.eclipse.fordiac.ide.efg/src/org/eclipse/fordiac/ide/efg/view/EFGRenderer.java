package org.eclipse.fordiac.ide.efg.view;

import org.eclipse.draw2d.ColorConstants;
import org.eclipse.draw2d.Figure;
import org.eclipse.draw2d.IFigure;
import org.eclipse.draw2d.Label;
import org.eclipse.draw2d.XYLayout;
import org.eclipse.draw2d.geometry.Rectangle;
import org.eclipse.elk.graph.ElkLabel;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.ElkShape;

public class EFGRenderer {
	public static IFigure buildGraph(ElkNode root) {
	    final Figure graphFig = new Figure();
	    graphFig.setLayoutManager(new XYLayout());
		graphFig.setOpaque(true);
		graphFig.setBackgroundColor(ColorConstants.white);

	    for (ElkNode topNode : root.getChildren()) {
	    	graphFig.add(buildNodeFig(topNode), getBounds(topNode));
	    }

	    return graphFig;
	}
	
	public static IFigure buildNodeFig(ElkNode node) {
		final Figure curNode = new Figure();
		curNode.setOpaque(true);
		curNode.setBackgroundColor(ColorConstants.lightBlue);
		curNode.setLayoutManager(new XYLayout());
		for (ElkLabel label : node.getLabels()) {
			IFigure labelFigure = createLabelFigure(label);
			curNode.add(labelFigure, getBounds(label));
		}
		return curNode;
	}
	
	public static IFigure createPortFigure(ElkNode node) {
		return null;
	}
	
	public static IFigure createLabelFigure(ElkLabel label) {
		Label labelFig = new Label(label.getText());
		return labelFig;
	}
	
	private static Rectangle getBounds(ElkShape shape) {
		int x = (int) Math.round(shape.getX());
		int y = (int) Math.round(shape.getY());
		int width = (int) Math.round(shape.getWidth());
		int height = (int) Math.round(shape.getHeight());
		return new Rectangle(x, y, width, height);
	}
}

