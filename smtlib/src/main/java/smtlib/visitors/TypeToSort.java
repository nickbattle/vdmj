/*******************************************************************************
 *
 *	Copyright (c) 2026 Nick Battle.
 *
 *	Author: Nick Battle
 *
 *	This file is part of VDMJ.
 *
 *	VDMJ is free software: you can redistribute it and/or modify
 *	it under the terms of the GNU General Public License as published by
 *	the Free Software Foundation, either version 3 of the License, or
 *	(at your option) any later version.
 *
 *	VDMJ is distributed in the hope that it will be useful,
 *	but WITHOUT ANY WARRANTY; without even the implied warranty of
 *	MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *	GNU General Public License for more details.
 *
 *	You should have received a copy of the GNU General Public License
 *	along with VDMJ.  If not, see &lt;http://www.gnu.org/licenses/&gt;.
 *	SPDX-License-Identifier: GPL-3.0-or-later
 *
 ******************************************************************************/

package smtlib.visitors;

import com.fujitsu.vdmj.tc.types.TCBooleanType;
import com.fujitsu.vdmj.tc.types.TCCharacterType;
import com.fujitsu.vdmj.tc.types.TCIntegerType;
import com.fujitsu.vdmj.tc.types.TCMapType;
import com.fujitsu.vdmj.tc.types.TCNamedType;
import com.fujitsu.vdmj.tc.types.TCNaturalOneType;
import com.fujitsu.vdmj.tc.types.TCNaturalType;
import com.fujitsu.vdmj.tc.types.TCOptionalType;
import com.fujitsu.vdmj.tc.types.TCRationalType;
import com.fujitsu.vdmj.tc.types.TCRealType;
import com.fujitsu.vdmj.tc.types.TCRecordType;
import com.fujitsu.vdmj.tc.types.TCSeqType;
import com.fujitsu.vdmj.tc.types.TCSetType;
import com.fujitsu.vdmj.tc.types.TCTokenType;
import com.fujitsu.vdmj.tc.types.TCType;
import com.fujitsu.vdmj.tc.types.visitors.TCTypeVisitor;
import com.fujitsu.vdmj.typechecker.Environment;
import smtlib.ast.Sort;
import smtlib.ast.Text;
import smtlib.solvers.Solver;

/**
 * Convert a TCType to an SMT Sort, without calculating a qualifier.
 */
public class TypeToSort extends TCTypeVisitor<Sort, Environment>
{
	private final Solver solver = Solver.getInstance();

	@Override
	public Sort caseType(TCType node, Environment env)
	{
		throw new UnsupportedOperationException("Cannot convert type: " + node);
	}

	@Override
	public Sort caseNaturalType(TCNaturalType node, Environment env)
	{
		return new Sort("Int");
	}

	@Override
	public Sort caseNaturalOneType(TCNaturalOneType node, Environment env)
	{
		return new Sort("Int");
	}

	@Override
	public Sort caseIntegerType(TCIntegerType node, Environment env)
	{
		return new Sort("Int");
	}

	@Override
	public Sort caseRationalType(TCRationalType node, Environment env)
	{
		return new Sort("Real");
	}

	@Override
	public Sort caseRealType(TCRealType node, Environment env)
	{
		return new Sort("Real");
	}

	@Override
	public Sort caseBooleanType(TCBooleanType node, Environment env)
	{
		return new Sort("Bool");
	}

	@Override
	public Sort caseCharacterType(TCCharacterType node, Environment arg)
	{
		return new Sort("Int");
	}

	@Override
	public Sort caseTokenType(TCTokenType node, Environment arg)
	{
		return new Sort("Int");
	}

	@Override
	public Sort caseSeqType(TCSeqType node, Environment env)
	{
		Sort esort = node.seqof.apply(this, env);
		return new Sort("Seq", esort);
	}

	@Override
	public Sort caseSetType(TCSetType node, Environment env)
	{
		Sort esort = node.setof.apply(this, env);
		return new Sort(solver.setType(esort), esort);
	}

	@Override
	public Sort caseMapType(TCMapType node, Environment env)
	{
		Sort keysort = node.from.apply(this, env);
		Sort valsort = node.to.apply(this, env);

		return new Sort(new Text("Array"), keysort, valsort);
	}

	@Override
	public Sort caseRecordType(TCRecordType node, Environment env)
	{
		return new Sort(node.name.getName());
	}

	@Override
	public Sort caseNamedType(TCNamedType node, Environment env)
	{
		return new Sort(node.type.apply(this, env));	// eg.A = B, B = nat gives A as nat
	}

	@Override
	public Sort caseOptionalType(TCOptionalType node, Environment arg)
	{
		Sort qsort = node.type.apply(this, arg);
		return new Sort("Option", qsort);
	}
}
