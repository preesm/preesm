// TODO Put copyright
package org.preesm.codegen.xtend.printer.c

import java.util.Date
import java.util.LinkedHashMap
import java.util.LinkedHashSet
import java.util.List
import org.preesm.codegen.model.Buffer
import org.preesm.codegen.model.Call
import org.preesm.codegen.model.CallBlock
import org.preesm.codegen.model.CoreBlock
import org.preesm.codegen.model.Delimiter
import org.preesm.codegen.model.Direction
import org.preesm.codegen.model.FifoCall
import org.preesm.codegen.model.FifoOperation
import org.preesm.codegen.model.FunctionCall
import org.preesm.codegen.model.LoopBlock
import org.preesm.codegen.model.NullBuffer
import org.preesm.codegen.model.PortDirection
import org.preesm.codegen.model.SharedMemoryCommunication
import org.preesm.codegen.model.SpecialCall
import org.preesm.codegen.model.Variable

/**
 * This printer is currently used to print C code only for STM32 cards
 *
 * @author mmegret
 */
class STMPrinter extends CPrinter {
	
	new() {
		// do not generate a main file
		super(false)
	}
	
}