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

import java.util.Collection;
import java.util.Vector;

import com.fujitsu.vdmj.tc.types.TCField;
import com.fujitsu.vdmj.tc.types.TCInvariantType;
import com.fujitsu.vdmj.tc.types.TCNamedType;
import com.fujitsu.vdmj.tc.types.TCRecordType;
import com.fujitsu.vdmj.tc.types.TCType;
import com.fujitsu.vdmj.tc.types.visitors.TCLeafTypeVisitor;
import com.fujitsu.vdmj.typechecker.Environment;

import smtlib.ast.DeclareDataType;
import smtlib.ast.DefineSort;
import smtlib.ast.Expression;
import smtlib.ast.Text;

public class TypeExpander extends TCLeafTypeVisitor<Object, Collection<Object>, Environment>
{
	private DefinitionExpander expander = DefinitionExpander.getInstance();
	private Globals globals = Globals.getInstance();

	@Override
	protected Collection<Object> newCollection()
	{
		return new Vector<Object>();
	}

	@Override
	public Collection<Object> caseType(TCType node, Environment arg)
	{
		return newCollection();
	}

	@Override
	public Collection<Object> caseInvariantType(TCInvariantType node, Environment arg)
	{
		if (node.orddef != null)
		{
			expander.expandFunction(node.orddef);
		}

		if (node.eqdef != null)
		{
			expander.expandFunction(node.eqdef);
		}

		if (node.invdef != null)
		{
			expander.expandFunction(node.invdef);
		}

		return newCollection();
	}

	@Override
	public Collection<Object> caseRecordType(TCRecordType node, Environment env)
	{
		if (!done.contains(node))
		{
			done.add(node);
			caseInvariantType(node, env);

			String typename = node.name.getName();
			Expression ctor = new Expression(new Text("mk_" + typename));

			for (TCField field: node.fields)
			{
				field.type.apply(this, env);
				QualifiedSort qsort = field.type.apply(new TypeToSMT("?"), env);
				ctor.add(new Expression(new Text(field.tag), qsort.sort));
			}

			expander.expandType(node);
			globals.addDataType(new DeclareDataType(node.name, ctor));
		}

		return newCollection();
	}

	@Override
	public Collection<Object> caseNamedType(TCNamedType node, Environment env)
	{
		if (!done.contains(node))
		{
			done.add(node);
			caseInvariantType(node, env);

			node.type.apply(this, env);
			QualifiedSort qsort = node.type.apply(new TypeToSMT("?"), env);

			expander.expandType(node);
			globals.addSort(new DefineSort(node.typename, qsort.sort));
		}

		return newCollection();
	}
}
