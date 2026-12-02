package com.servicehub.servicehub_api.v1;

public class HubProblem extends RuntimeException {
 public final int status;
 public final String type;
 public HubProblem(int status,String type,String detail) { super(detail); this.status=status; this.type=type; }
 public static HubProblem missing() { return new HubProblem(404,"not-found","Recurso não encontrado."); }
 public static HubProblem forbidden() { return new HubProblem(403,"forbidden","Você não tem permissão para acessar este recurso."); }
 public static HubProblem rule(String detail) { return new HubProblem(409,"business-rule",detail); }
}
