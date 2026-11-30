package org.eclipse.fordiac.ide.efg.graph;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.eclipse.elk.core.options.CoreOptions;
import org.eclipse.elk.core.options.PortAlignment;
import org.eclipse.elk.core.options.PortSide;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.ElkPort;
import org.eclipse.elk.graph.util.ElkGraphUtil;
import org.eclipse.emf.common.util.EList;
import org.eclipse.fordiac.ide.model.libraryElement.BasicFBType;
import org.eclipse.fordiac.ide.model.libraryElement.BlockFBNetworkElement;
import org.eclipse.fordiac.ide.model.libraryElement.CompositeFBType;
import org.eclipse.fordiac.ide.model.libraryElement.Event;
import org.eclipse.fordiac.ide.model.libraryElement.EventConnection;
import org.eclipse.fordiac.ide.model.libraryElement.FBNetwork;
import org.eclipse.fordiac.ide.model.libraryElement.IInterfaceElement;
import org.eclipse.fordiac.ide.model.libraryElement.ServiceInterfaceFBType;
import org.eclipse.fordiac.ide.model.libraryElement.SimpleFBType;

public class EFGBuilder {
	
	public static ElkNode build(FBNetwork fbNetwork) {
		ElkNode graph = ElkGraphUtil.createGraph();
		
		Map<BlockFBNetworkElement, ElkNode> nodes = new HashMap<>();
		
		List<BlockFBNetworkElement> FBelements = fbNetwork.getBlockFBNetworkElements().toList();
		for(BlockFBNetworkElement FBelement : FBelements) {  //create elknode for each block in the network
			//TODO  adapt for different blocks
			ElkNode fbNode =  createFBNode(FBelement);
			if (fbNode != null) {
				fbNode.setParent(graph);
				nodes.put(FBelement, fbNode);
			}
		}
		
		List<EventConnection> FBedges = fbNetwork.getEventConnections();
		for(EventConnection FBedge : FBedges) { //create outher edges between the elknodes
			IInterfaceElement source = FBedge.getSource();
			IInterfaceElement target = FBedge.getDestination();
			ElkNode sourceNode = nodes.get(source.getBlockFBNetworkElement());
			ElkNode targetNode = nodes.get(target.getBlockFBNetworkElement());
			ElkPort sourcePort = findPort(sourceNode, source.getName());
			ElkPort targetPort = findPort(targetNode, target.getName());
			if (sourcePort == null || targetPort == null) {
				continue;
			}
			ElkGraphUtil.createSimpleEdge(sourcePort, targetPort);
		}
		
		return graph;
	}
	

	private static ElkPort findPort(ElkNode node, String portName) {
		if (node == null) {
			return null;
		}
		return node.getPorts().stream()
				.filter(port -> portName.equals(port.getIdentifier()))
				.findFirst()
				.orElse(null);
	}
	
	private static ElkNode createFBNode(BlockFBNetworkElement fbElement) {
		return switch(fbElement.getType()) {
		case BasicFBType bfb -> null;
		case SimpleFBType sfb -> createSimpleFBNode(fbElement);
		case CompositeFBType cfb -> null; //TODO
		case ServiceInterfaceFBType sifb -> null;
		default -> null;
		};
	}

	
	private static ElkNode createSimpleFBNode(BlockFBNetworkElement fbElement) {
		ElkNode sfbNode = ElkGraphUtil.createNode(null);
		ElkGraphUtil.createLabel(fbElement.getName(), sfbNode); //label the group node
		
		EList<Event> eventInputs = fbElement.getTypeInterface().getEventInputs(); //simple block only has one input port
		EList<Event> eventOutputs = fbElement.getTypeInterface().getEventOutputs(); //simple block only has one output port
		for (final Event event : eventInputs) {
			final ElkPort inputPort = ElkGraphUtil.createPort(sfbNode);
			inputPort.setIdentifier(event.getName());
			inputPort.setProperty(CoreOptions.PORT_SIDE, PortSide.WEST);
			inputPort.setProperty(CoreOptions.PORT_ALIGNMENT_WEST, PortAlignment.DISTRIBUTED);
		}
		for (final Event event : eventOutputs) {
			final ElkPort outputPort = ElkGraphUtil.createPort(sfbNode);
			outputPort.setIdentifier(event.getName());
			outputPort.setProperty(CoreOptions.PORT_SIDE, PortSide.EAST);
			outputPort.setProperty(CoreOptions.PORT_ALIGNMENT_EAST, PortAlignment.DISTRIBUTED);
		}
		
		return sfbNode;
	}
	
}
