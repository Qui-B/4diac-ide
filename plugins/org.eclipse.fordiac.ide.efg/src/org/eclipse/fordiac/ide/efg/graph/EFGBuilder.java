package org.eclipse.fordiac.ide.efg.graph;

import java.util.ArrayList;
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
			ElkNode node = createFBNode(graph, FBelement);
			nodes.put(FBelement, node);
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
	

	
	
	private static ElkNode createFBNode(ElkNode graph, BlockFBNetworkElement fbElement) {
		ElkNode node = ElkGraphUtil.createNode(graph); //assign to graph here to ensure inner edges get assigned correctly
		
		ElkGraphUtil.createLabel(fbElement.getName(), node); //label the node
		Ports ports = createPorts(node, fbElement);
		
		switch(fbElement.getType()) {  //edge creation
		case BasicFBType bfb: 
			//TODO
			break;
		case SimpleFBType sfb:
			ElkGraphUtil.createSimpleEdge(ports.InputPorts.getFirst(), ports.OutputPorts.getFirst());
			break;
		case CompositeFBType cfb:
			//TODO
			break;
		case ServiceInterfaceFBType sifb:
			//TODO
			break;
		default:
			break;
		};
		return node;
	}
	
	
	//==Helper Methods==
	record Ports(List<ElkPort> InputPorts, List<ElkPort> OutputPorts) {}
	
	private static Ports createPorts(ElkNode targetNode, BlockFBNetworkElement fbElement) {
		EList<Event> eventInputs = fbElement.getTypeInterface().getEventInputs(); //simple block only has one input port
		EList<Event> eventOutputs = fbElement.getTypeInterface().getEventOutputs(); //simple block only has one output port
		ArrayList<ElkPort> inputPorts = new ArrayList<>();
		ArrayList<ElkPort> outputPorts = new ArrayList<>();
		for (final Event event : eventInputs) {
			final ElkPort inputPort = ElkGraphUtil.createPort(targetNode);
			inputPort.setIdentifier(event.getName());
			inputPort.setProperty(CoreOptions.PORT_SIDE, PortSide.WEST);
			inputPort.setProperty(CoreOptions.PORT_ALIGNMENT_WEST, PortAlignment.DISTRIBUTED);
			
			inputPorts.add(inputPort);
		}
		for (final Event event : eventOutputs) {
			final ElkPort outputPort = ElkGraphUtil.createPort(targetNode);
			outputPort.setIdentifier(event.getName());
			outputPort.setProperty(CoreOptions.PORT_SIDE, PortSide.EAST);
			outputPort.setProperty(CoreOptions.PORT_ALIGNMENT_EAST, PortAlignment.DISTRIBUTED);
			
			outputPorts.add(outputPort);
		}
		
		return new Ports(inputPorts, outputPorts);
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
	
	
	
	
	
	
	
	
	
	
	
}
