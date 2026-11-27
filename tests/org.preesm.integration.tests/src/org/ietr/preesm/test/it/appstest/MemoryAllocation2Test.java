
package org.ietr.preesm.test.it.appstest;

import java.io.IOException;
import java.util.stream.Stream;
import org.eclipse.core.runtime.CoreException;
import org.ietr.preesm.test.it.api.WorkflowRunner;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 *
 */
public class MemoryAllocation2Test {

  final String workflow;
  final String scenario;
  final String projectName;

  /**
   */
  public MemoryAllocation2Test(final String workflow, final String scenario, final String projectName) {
    this.scenario = scenario;
    this.workflow = workflow;
    this.projectName = projectName;
  }

  static Stream<Arguments> data() {

    final String projectName = "org.preesm.algorithm.memory.allocation2.test";
    final String scenarios = "bufferAggregate.scenario";
    final String[] workflows = { "CodegenApproxStableSet2.workflow", "CodegenExactStableSet2.workflow",
      "CodegenBasic2.workflow", "CodegenFirstFit2.workflow", "CodegenBestFit2.workflow", "CodegenShuffle2.workflow" };
    // "CodegenScheduling.workflow" isn't supported anymore

    return Stream.of(workflows)
        .flatMap(workflow -> Stream.of(scenarios).map(scenario -> Arguments.of(workflow, scenario, projectName)));
  }

  @ParameterizedTest(name = "{2} - {0} - {1}")
  @MethodSource("data")
  public void test() throws IOException, CoreException {
    final String workflowFilePathStr = "/Workflows/" + workflow;
    final String scenarioFilePathStr = "/Scenarios/" + scenario;
    final boolean success = WorkflowRunner.runWorkFlow(null, projectName, workflowFilePathStr, scenarioFilePathStr);
    Assertions.assertTrue(success, () -> "Workflow [" + workflow + "] with scenario [" + scenario + "] caused failure");
  }
}
