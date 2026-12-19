using System;
using System.Diagnostics;
using System.Text.RegularExpressions;

// Supabase CLI 3.6 runs docker with "-p hostPort:containerPort".
// Docker Desktop can ignore the network's host_binding_ipv4. Specify the IP
// on each publish, leaving quoted commands, environment and stdio intact.
internal static class LoopbackDocker
{
    static int Main()
    {
        string args = Regex.Replace(Environment.CommandLine, @"^(?:""[^""]+""|\S+)\s*", "");
        args = Regex.Replace(args, @"(?<!\S)(-p |--publish[ =])(?=\d+:\d+\b)", "${1}127.0.0.1:");
        var docker = new ProcessStartInfo(Environment.GetEnvironmentVariable("PESHEHOD_DOCKER"), args);
        docker.UseShellExecute = false;
        using (var process = Process.Start(docker))
        {
            process.WaitForExit();
            return process.ExitCode;
        }
    }
}
