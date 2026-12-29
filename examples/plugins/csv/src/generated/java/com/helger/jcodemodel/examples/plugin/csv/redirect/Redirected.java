/**
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * 
 *         http://www.apache.org/licenses/LICENSE-2.0
 * 
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.helger.jcodemodel.examples.plugin.csv.redirect;

import java.util.Optional;

public class Redirected {
    private ABC abc;
    private Boolean b;

    /**
     * set the {@link #abc}
     */
    public void setAbc(ABC abc) {
        this.abc = abc;
    }

    /**
     * set the {@link #b}
     */
    public void setB(Boolean b) {
        this.b = b;
    }

    public void setA(int a) {
        abc.setA(a);
    }

    public int getA() {
        return abc.getA();
    }

    public void setB(boolean b) {
        abc.setB(b);
    }

    public boolean getB() {
        return abc.getB();
    }

    public void setC(char c) {
        abc.setC(c);
    }

    public char getC() {
        return abc.getC();
    }

    public boolean booleanValue() {
        return b.booleanValue();
    }

    public int compareTo(Boolean arg0) {
        return b.compareTo(arg0);
    }

    public Optional describeConstable() {
        return b.describeConstable();
    }

    public boolean equals(Object arg0) {
        return b.equals(arg0);
    }
}
