package org.preesm.algorithm.clustering;

import java.util.HashMap;
import java.util.Map;
import org.eclipse.core.runtime.IProgressMonitor;
import org.preesm.algorithm.clustering.heuristics.HeuristicGetter;
import org.preesm.algorithm.clustering.identification.ClusterIdentifier;
import org.preesm.commons.doc.annotations.Parameter;
import org.preesm.commons.doc.annotations.Port;
import org.preesm.commons.doc.annotations.PreesmTask;
import org.preesm.commons.doc.annotations.Value;
import org.preesm.model.pisdf.PiGraph;
import org.preesm.model.scenario.Scenario;
import org.preesm.model.slam.Design;
import org.preesm.workflow.elements.Workflow;
import org.preesm.workflow.implement.AbstractTaskImplementation;
import org.preesm.workflow.implement.AbstractWorkflowNodeImplementation;

@PreesmTask(id = "clustering.creation", name = "Clustering", category = "Graph Transformation",

    parameters = {

      @Parameter(name = ClusterCreationTask.PARAM_VERTICAL_HEURISTIC,
          description = "Describe which heuristic vertically clusterizes the graph. If there is not enough or "
              + "too many hierarchical level following the heuristic, it creates or regroup hierarchical levels. "
              + "This parameter is optional. and can be set to 'None'.",
          values = { @Value(name = HeuristicGetter.NONE, effect = "The input graph keeps its original hierarchy"),
            @Value(name = HeuristicGetter.DOWNWARD_WEIGHT_PROPAGATION, effect = "The input graph keeps its original "
                + "hierarchy, but if a subgraph S is repeated X times, X is transfered to its actors, and S repeats "
                + "only 1 time. For instance, if S repeats itself 5 times and contains an actor A repeated 3 times, "
                + "after the vertical clustering pass, S repetition value (RV) is set to 1, and A RV is set to 15."
                + "This allows to create new clustering opportunities, in a simple way. If one of the subgraph's fifo "
                + "has a delay, this won't apply to avoid bad behavior.") }),

      @Parameter(name = ClusterCreationTask.PARAM_HORIZONTAL_HEURISTIC,
          description = "Describe which heuristics horizontally clusterize the graph, and its subgraphs. "
              + "Multiple heuristics can be used one after another. "
              + "To indicate the use of heuristic X then Y, write 'X, Y' (for instance: URC, SRV)",
          values = { @Value(name = HeuristicGetter.URC_IDENTIFIER,
              effect = "The Unique Repetition Count (URC) regroups together the actors that are adjacent,form a chain, "
                  + "and have the same repetition rate. "),
            @Value(name = HeuristicGetter.SRV_IDENTIFIER,
                effect = "The Single Repetition Vector (SRV) creates clusters that contain only one actor, "
                    + "with a repetition count higher than the number of processing elements. "
                    + "Even if the cluster contains one actor, the DAG will be smaller since the cluster "
                    + "in the top level will have a lower repetition count than the actor contained in it."),
            @Value(name = HeuristicGetter.SIMPLE_FPGA_IDENTIFIER,
                effect = "[WIP] This heuristic creates clusters only composed of actor mapped on FPGA. "
                    + "This heuristic works with the special FPGA scheduling method.") }),

      @Parameter(name = ClusterCreationTask.PARAM_BALANCING_HEURISTIC,
          description = "Name of which heuristic balances the clusters in the graph. "
              + "By default, clusters are set to its maximal repetition.",
          values = {
            @Value(name = HeuristicGetter.COMPLETE_BALANCING,
                effect = "It handles balancing even if the repetition count of cluster is not divisible "
                    + "by number of available processing elements, by duplicating it and adding fork/join actors."),
            @Value(name = HeuristicGetter.BASIC_BALANCING,
                effect = "It handles balancing only if repetition count of cluster is a divisor "
                    + "of the number of available processing elements. It is better to use the complete balancer,"
                    + " as it is robust to a larger variety of graphs.") }),

      @Parameter(name = ClusterCreationTask.PARAM_VERBOSE, description = "More or less logs",
          values = { @Value(name = ClusterCreationTask.VALUE_TRUE), @Value(name = ClusterCreationTask.VALUE_FALSE) }),

      @Parameter(name = ClusterCreationTask.PARAM_DEBUG,
          description = "Enable debug mode. It exports the intermediate graphs in the file "
              + "Algo/generated/clustering-debug)",
          values = { @Value(name = ClusterCreationTask.VALUE_FALSE), @Value(name = ClusterCreationTask.VALUE_TRUE) }) },

    inputs = {
      @Port(name = AbstractWorkflowNodeImplementation.KEY_SCENARIO, type = Scenario.class,
          description = "Input scenario"),
      @Port(name = AbstractWorkflowNodeImplementation.KEY_PI_GRAPH, type = PiGraph.class,
          description = "Input PiGraph algorithm"),
      @Port(name = AbstractWorkflowNodeImplementation.KEY_ARCHITECTURE, type = Design.class,
          description = "Input S-LAM architecture graph") },

    outputs = {
      @Port(name = AbstractWorkflowNodeImplementation.KEY_PI_GRAPH, type = PiGraph.class,
          description = "Output PiGraph algorithm, modified by clustering heuristics. "
              + "Be aware that the input graph has been copied before doing transformations. "
              + "The output graph is then a copy of the input graph."),
      @Port(name = AbstractWorkflowNodeImplementation.KEY_SCENARIO, type = Scenario.class,
          description = "Modified scenario, with the clusters constraints") },

    description = """
        The granularity of a graph is usually thinner than the one of the target architecture.\
        One can then adapt the granularity of the graph to match the one of the architecture. \
        This simplifies the graph and greatly reduces the allocation resources cost, \
        while increasing latency by a negligible amount.

        This task is cut in three steps:
        - _Vertical clustering_, reshaping the hierarchy of the graph.
        - _Horizontal clustering_, reducing the the size of each subgraph by creating clusters.
        - _Balancing clusters_, modifying the repetition value of each clusters according to the architecture.

        These steps behaviors are described with heuristics, being interchangeable. \
        If the user wants to create a heuristic, he will have to create it in the source code of PREESM, \
        in the package org.preesm.algorithm.clustering. \
        The created heuristic will have to inherit from a heuristic class \
        (located in the package org.preesm.algorithm.clustering.heuristics). \
        Each heuristic type has an abstract class or interface here.
        Then, this heuristic has to be added in the static method getHeuristic of the HeuristicGetter class. \
        This way, the heuristic will be retrieved by the workflow. For more infos, go check the source code.""",

    shortDescription = """
        The clutering task adapts the granulary of the graph to the target architecture.
        This simplifies the graph and greatly reduces the allocation resources cost,
        while increasing latency by a negligible amount.
        """,

    seeAlso = "Renaud, Ophélie, Dylan Gageot, Karol Desnos, et Jean-François Nezan. "
        + "SCAPE: HW-Aware Clustering of Dataflow Actors for Tunable Scheduling Complexity. "
        + "In Design and Architecture for Signal and Image Processing, 2023. "
        + "\n- Renaud, Ophelie, Naouel Haggui, Karol Desnos, et J. F. Nezan. "
        + "Automated Clustering and Pipelining of Dataflow Actors for Controlled Scheduling Complexity. "
        + "22 octobre 2023."

)
public class ClusterCreationTask extends AbstractTaskImplementation {

  public static final String PARAM_VERTICAL_HEURISTIC = "Vertical heuristic";

  public static final String PARAM_HORIZONTAL_HEURISTIC = "Horizontal heuristic";

  public static final String PARAM_MAPPING_HEURISTIC = "Mapping heuristic";

  public static final String PARAM_BALANCING_HEURISTIC = "Balancing heuristic";

  public static final String PARAM_SCHEDULING_HEURISTIC = "Scheduling heuristic";

  public static final String PARAM_ALLOCATION_HEURISTIC = "Allocation heuristic";

  public static final String PARAM_VERBOSE = "Verbose";

  public static final String PARAM_DEBUG = "Debug";
  public static final String VALUE_TRUE  = "True";
  public static final String VALUE_FALSE = "False";

  @Override
  public Map<String, Object> execute(Map<String, Object> inputs, Map<String, String> parameters,
      IProgressMonitor monitor, String nodeName, Workflow workflow) {

    // Getting inputs
    PiGraph algorithm = (PiGraph) inputs.get(AbstractWorkflowNodeImplementation.KEY_PI_GRAPH);
    final Design architecture = (Design) inputs.get(AbstractWorkflowNodeImplementation.KEY_ARCHITECTURE);
    final Scenario scenario = (Scenario) inputs.get(AbstractWorkflowNodeImplementation.KEY_SCENARIO);

    // Here, the algorithm parameter will be modified. It will no longer contain actors in clusters, but will contain
    // directly the clusters.The scenario parameter will also be modified. The clusters constraints will be added to the
    // scenario.
    algorithm = ClusterIdentifier.identify(algorithm /* will be modified */, scenario /* will be modified */,
        architecture, parameters, workflow);

    final Map<String, Object> outputs = new HashMap<>();

    outputs.put(AbstractWorkflowNodeImplementation.KEY_PI_GRAPH, algorithm);
    outputs.put(AbstractWorkflowNodeImplementation.KEY_SCENARIO, scenario);
    return outputs;
  }

  @Override
  public Map<String, String> getDefaultParameters() {
    final Map<String, String> result = new HashMap<>();
    result.put(ClusterCreationTask.PARAM_VERTICAL_HEURISTIC, HeuristicGetter.NONE);
    result.put(ClusterCreationTask.PARAM_HORIZONTAL_HEURISTIC,
        HeuristicGetter.URC_IDENTIFIER + ", " + HeuristicGetter.SRV_IDENTIFIER);
    result.put(ClusterCreationTask.PARAM_BALANCING_HEURISTIC, HeuristicGetter.COMPLETE_BALANCING);
    result.put(ClusterCreationTask.PARAM_VERBOSE, "true");
    return result;
  }

  @Override
  public String monitorMessage() {
    return "Identifies and balances clusters in graph";
  }

}
