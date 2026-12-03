package org.eclipse.fordiac.ide.efg.view;

import org.eclipse.draw2d.ColorConstants;
import org.eclipse.draw2d.Ellipse;
import org.eclipse.draw2d.Figure;
import org.eclipse.draw2d.IClippingStrategy;
import org.eclipse.draw2d.Label;
import org.eclipse.draw2d.LineBorder;
import org.eclipse.draw2d.PolygonDecoration;
import org.eclipse.draw2d.PolylineConnection;
import org.eclipse.draw2d.XYLayout;
import org.eclipse.draw2d.geometry.PointList;
import org.eclipse.draw2d.geometry.Rectangle;
import org.eclipse.elk.graph.ElkBendPoint;
import org.eclipse.elk.graph.ElkEdge;
import org.eclipse.elk.graph.ElkEdgeSection;
import org.eclipse.elk.graph.ElkLabel;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.ElkPort;
import org.eclipse.elk.graph.ElkShape;
import org.eclipse.emf.common.util.EList;

public class EFGRenderer {
	private static final int CLIP_EXTENT = 100_000;
	private static final IClippingStrategy LARGE_CLIP = childFigure -> new Rectangle[] { //required so ports outside of nodes are not clipped away
			new Rectangle(-CLIP_EXTENT, -CLIP_EXTENT, 2 * CLIP_EXTENT, 2 * CLIP_EXTENT) };
	
	public static Figure buildGraph(ElkNode root) {
		Figure graphFig = new Figure();
		graphFig.setLayoutManager(new XYLayout());
		graphFig.setClippingStrategy(LARGE_CLIP);
		graphFig.setOpaque(true);
		graphFig.setBackgroundColor(ColorConstants.white);

		
		for (ElkNode topNode : root.getChildren()) {
			graphFig.add(buildNodeFig(topNode), getBounds(topNode));
		}
		for (ElkEdge outherEdge : root.getContainedEdges()) { //outher edges between functionblocks
			graphFig.add(createEdge(outherEdge));
		}

		return graphFig;
	}

	private static PolylineConnection createEdge(ElkEdge edge) {
		ElkEdgeSection section = edge.getSections().getFirst(); //SUS: for non hyperedges only first section is relevant
		final PointList points = new PointList();
		
		
		points.addPoint((int) Math.round(section.getStartX()+9), (int) Math.round(section.getStartY()));
		EList<ElkBendPoint> bendPoints =  section.getBendPoints();
		for(int i = 1; i < bendPoints.size()-1; i++) { //drop first leads to cleaner edge starts
			points.addPoint((int) Math.round(bendPoints.get(i).getX()), (int) Math.round(bendPoints.get(i).getY()));
		}
		points.addPoint((int) Math.round(section.getEndX()-9), (int) Math.round(section.getEndY())); 
		

		final PolylineConnection edgeFigure = new PolylineConnection();
		edgeFigure.setPoints(points);
		edgeFigure.setForegroundColor(ColorConstants.red);
		edgeFigure.setLineWidth(2);
		
		PolygonDecoration arrowHead = new PolygonDecoration();
		arrowHead.setTemplate(PolygonDecoration.TRIANGLE_TIP);
		edgeFigure.setTargetDecoration(arrowHead);
		
		return edgeFigure;
	}

	/*private PolylineConnection createCustomEdge(ElkEdge edge) {
		ElkPort source = (ElkPort) edge.getSources().getFirst();
		ElkPort target = (ElkPort) edge.getTargets().getFirst();

		final PointList points = new PointList();
		points.addPoint(
				(int) Math.round(source.getX() + source.getWidth()),
				(int) Math.round(source.getY() + source.getHeight() / 2));
		points.addPoint(
				(int) Math.round(target.getX()),
				(int) Math.round(target.getY() + target.getHeight() / 2));

		final PolylineConnection edgeFigure = new PolylineConnection();
		edgeFigure.setPoints(points);
		edgeFigure.setForegroundColor(ColorConstants.darkGray);
		edgeFigure.setLineWidth(2);

		final PolygonDecoration arrowHead = new PolygonDecoration();
		arrowHead.setTemplate(PolygonDecoration.TRIANGLE_TIP);
		edgeFigure.setTargetDecoration(arrowHead);
		return edgeFigure;
	}*/
	
	private static Figure buildNodeFig(ElkNode node) {

		final Figure nodeFig = new Figure();
		nodeFig.setLayoutManager(new XYLayout());
		nodeFig.setOpaque(true);
		nodeFig.setBackgroundColor(ColorConstants.white);
		nodeFig.setBorder(new LineBorder(ColorConstants.black, 1));
		nodeFig.setClippingStrategy(LARGE_CLIP);
		
		for (ElkLabel label : node.getLabels()) {
			Figure labelFig = createLabelFigure(label);
			nodeFig.add(labelFig, getBounds(label));
		}
		for (ElkPort port : node.getPorts()) {
			Figure portFig = createPortFigure();
			nodeFig.add(portFig, getBounds(port));
		}
		for(ElkEdge innerEdge : node.getContainedEdges()) {
			nodeFig.add(createEdge(innerEdge));
		}
		return nodeFig;
	}

	

	public static Figure createPortFigure() {
		Ellipse figure = new Ellipse();
		figure.setOpaque(true);
		figure.setBackgroundColor(ColorConstants.black);
		return figure;
	}

	public static Figure createLabelFigure(ElkLabel label) {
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
