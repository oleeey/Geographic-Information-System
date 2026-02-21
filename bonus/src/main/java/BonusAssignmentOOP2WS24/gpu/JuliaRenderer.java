package BonusAssignmentOOP2WS24.gpu;

import BonusAssignmentOOP2WS24.FractalRenderOptions;
import static org.lwjgl.opengl.GL30.*;

public class JuliaRenderer extends RenderWindow {

    protected int uniformPower;
    protected int uniformMaxIterations;
    protected int colorMode;
    protected int uniformJuliaR;
    protected int uniformJuliaI;

    @Override
    public void init(FractalRenderOptions options) {
        super.init(options);

        this.uniformPower = glGetUniformLocation(shaderProgram.getProgram(), "power");
        this.colorMode = glGetUniformLocation(shaderProgram.getProgram(), "colorMode");
        this.uniformMaxIterations = glGetUniformLocation(shaderProgram.getProgram(), "maxIterations");
        this.uniformJuliaR = glGetUniformLocation(shaderProgram.getProgram(), "juliaR");
        this.uniformJuliaI = glGetUniformLocation(shaderProgram.getProgram(), "juliaI");
    }

    @Override
    protected ShaderSourceStrategy getShaderStrategy() {
        return new FileShaderSourceStrategy("complexPlane.vert", "julia.frag");
    }

    @Override
    protected void afterClear(FractalRenderOptions options) {
        // TODO
        glUniform1f(uniformPower, (float) options.getPower());
        glUniform1i(uniformMaxIterations, options.getIterations());
        glUniform1i(colorMode, options.getMode().ordinal());
        glUniform1f(uniformJuliaR, (float) options.getJuliaR());
        glUniform1f(uniformJuliaI, (float) options.getJuliaI());
    }
}