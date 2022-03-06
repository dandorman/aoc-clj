(ns aoc.y2020.d14.common
  (:require [clojure.string :as str]))

(defn parse-command [input]
  (cond
    (str/starts-with? input "mask")
    {:cmd :mask :val (re-find #"[X10]{36}" input)}

    (str/starts-with? input "mem")
    (let [[_ reg val] (re-matches #"mem\[(\d+)\] = (\d+)" input)]
      {:cmd :mem :reg (Long/parseLong reg) :val (Long/parseLong val)})

    :else
    (throw (ex-info "unrecognized command" {:input input}))))
