package BonusAssignmentOOP2WS24.gpu;

import BonusAssignmentOOP2WS24.FractalRenderOptions;
import static org.lwjgl.opengl.GL30.*;

public class BurningShipRenderer extends RenderWindow {

    protected int uniformPower;
    protected int uniformMaxIterations;
    protected int colorMode;

    @Override
    public void init(FractalRenderOptions options) {
        // TODO
        super.init(options);

        this.uniformPower = glGetUniformLocation(shaderProgram.getProgram(), "power");
        this.colorMode = glGetUniformLocation(shaderProgram.getProgram(), "colorMode");
        this.uniformMaxIterations = glGetUniformLocation(shaderProgram.getProgram(), "maxIterations");
    }

    @Override
    protected ShaderSourceStrategy getShaderStrategy() {
        return new FileShaderSourceStrategy("complexPlane.vert", "burningShip.frag");
    }

    @Override
    protected void afterClear(FractalRenderOptions options) {
        // TODO
        glUniform1f(uniformPower, (float) options.getPower());
        glUniform1i(uniformMaxIterations, options.getIterations());
        glUniform1i(colorMode, options.getMode().ordinal());
    }
}