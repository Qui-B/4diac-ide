package org.eclipse.fordiac.ide.efg.view;

import java.util.ArrayList;

import org.eclipse.draw2d.ColorConstants;
import org.eclipse.draw2d.Ellipse;
import org.eclipse.draw2d.Figure;
import org.eclipse.draw2d.IClippingStrategy;
import org.eclipse.draw2d.Label;
import org.eclipse.draw2d.LineBorder;
import org.eclipse.draw2d.PolygonDecoration;
import org.eclipse.draw2d.PolylineConnection;
import org.eclipse.draw2d.XYLayout;
import org.eclipse.draw2d.geometry.Point;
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
	
	static Figure buildNodeFig(ElkNode node) {
		final Figure nodeFig = new Figure();
		nodeFig.setLayoutManager(new XYLayout());
		nodeFig.setClippingStrategy(LARGE_CLIP);
		nodeFig.setOpaque(true);
		nodeFig.setBackgroundColor(ColorConstants.white);
		
		Point nodeFigTopLeft = getBounds(node).getTopLeft();
		if(node.getParent()  != null) { //skip border drawing of root container
			nodeFig.setBorder(new LineBorder(ColorConstants.black, 1));
			for (ElkLabel label : node.getLabels()) {
				Figure labelFig = createLabelFig(label);
				nodeFig.add(labelFig, getBounds(label));
			}
			
		}
		//seperate inner from outher edges to ensure inner edges to ensure:
		//-inner edges are draw after the childnodes so the childnodes don't obscure them
		//-outher edges are draw before child nodes so port labels sit over outher edges
		ArrayList<ElkEdge> childInnerEdges = new ArrayList<>(); 
		ArrayList<ElkEdge> childFBEdges = new ArrayList<>();
		for(ElkEdge containedEdge : node.getContainedEdges()) {
			if(isInnerEdge(containedEdge)) {
				childInnerEdges.add(containedEdge);
			}
			else {
				childFBEdges.add(containedEdge);
			}
		}
		
		for(ElkEdge childFBEdge : childFBEdges) {
			PolylineConnection edgeFig  = createEdgeFig(childFBEdge);
			edgeFig.getPoints().translate(nodeFigTopLeft); //manually translate relative edge coordinates (draw2d doesn't handle this)
			nodeFig.add(edgeFig);
		}
		
		for(ElkNode childNode : node.getChildren()) {
			Figure childNodeFig = buildNodeFig(childNode);
			nodeFig.add(childNodeFig, getBounds(childNode));
		}
		for(ElkEdge innerEdge : childInnerEdges) {
			PolylineConnection edgeFig  = createEdgeFig(innerEdge);
			edgeFig.getPoints().translate(nodeFigTopLeft); //manually translate relative edge coordinates (draw2d doesn't handle this)
			nodeFig.add(edgeFig);
		}
		for (ElkPort port : node.getPorts()) { //draw ports last to enusre their label is over the edges
			Figure portFig = createPortFig(port);
			nodeFig.add(portFig, getBounds(port));
		}
		
		return nodeFig;
	}
	
	
	private static final int PORT_X_OFFSET = 9;
	private static PolylineConnection createEdgeFig(ElkEdge edge) { //manually offset edges as id
		ElkEdgeSection section = edge.getSections().getFirst(); //for non hyperedges only first section is relevant
		final PointList points = new PointList();
		
		points.addPoint((int) Math.round(section.getStartX()+PORT_X_OFFSET), (int) Math.round(section.getStartY()));
		EList<ElkBendPoint> bendPoints =  section.getBendPoints();
		for(int i = 1; i < bendPoints.size()-1; i++) { //drop first leads to cleaner edge starts
			points.addPoint((int) Math.round(bendPoints.get(i).getX()), (int) Math.round(bendPoints.get(i).getY()));
		}
		points.addPoint((int) Math.round(section.getEndX()-PORT_X_OFFSET), (int) Math.round(section.getEndY())); 

		final PolylineConnection edgeFigure = new PolylineConnection();
		edgeFigure.setPoints(points);
		edgeFigure.setForegroundColor(ColorConstants.red);
		edgeFigure.setLineWidth(2);
		
		PolygonDecoration arrowHead = new PolygonDecoration();
		arrowHead.setTemplate(PolygonDecoration.TRIANGLE_TIP);
		edgeFigure.setTargetDecoration(arrowHead);
		
		return edgeFigure;
	}

	private static Figure createPortFig(ElkPort port) {
		Ellipse portFig = new Ellipse();
		portFig.setLayoutManager(new XYLayout());
		portFig.setClippingStrategy(LARGE_CLIP);
		portFig.setOpaque(true);
		portFig.setBackgroundColor(ColorConstants.black);
		for(ElkLabel label : port.getLabels()) {
			Figure labelFig = createLabelFig(label);
			portFig.add(labelFig, getBounds(label));
		}
		return portFig;
	}

	private static Figure createLabelFig(ElkLabel label) {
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
	
	private static boolean isInnerEdge(ElkEdge edge) { //determines if an edge goes from the input port to the output port of the same fb and is therefore an inner edge
		ElkShape srcShape = edge.getSources().getFirst();
		ElkShape dstShape = edge.getTargets().getFirst();
		if(srcShape instanceof ElkPort srcPort && dstShape instanceof ElkPort dstPort) {
			if(srcPort.getParent().equals(dstPort.getParent())) {
				return true;
			}
		}
		return false;
	}
	
}
