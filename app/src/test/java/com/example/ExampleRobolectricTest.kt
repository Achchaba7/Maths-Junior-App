package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.model.DifficultyLevel
import com.example.model.OperationType
import com.example.util.MathProblemGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Maths Junior", appName)
  }

  @Test
  fun `verify addition problem generation`() {
    val problem = MathProblemGenerator.generateProblem(OperationType.ADDITION, DifficultyLevel.LEVEL_1)
    assertEquals(problem.topNumber + problem.bottomNumber, problem.expectedResult)
    assertEquals(OperationType.ADDITION, problem.operation)
  }

  @Test
  fun `verify subtraction problem generation`() {
    val problem = MathProblemGenerator.generateProblem(OperationType.SUBTRACTION, DifficultyLevel.LEVEL_2)
    assertTrue("Top number should be >= bottom number", problem.topNumber >= problem.bottomNumber)
    assertEquals(problem.topNumber - problem.bottomNumber, problem.expectedResult)
  }

  @Test
  fun `verify multiplication problem generation`() {
    val problem = MathProblemGenerator.generateProblem(OperationType.MULTIPLICATION, DifficultyLevel.LEVEL_3)
    assertEquals(problem.topNumber * problem.bottomNumber, problem.expectedResult)
    assertEquals(OperationType.MULTIPLICATION, problem.operation)
  }
}

