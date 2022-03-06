(ns aoc.y2020.d14.part-1
  (:require [aoc.y2020.d14.common :refer [parse-command]]))

(defn parse-mask [input]
  (let [ops (->> input
                 reverse
                 (map-indexed (fn [i s]
                                (case s
                                  \1 #(bit-set % i)
                                  \0 #(bit-clear % i)
                                  nil)))
                 (keep identity))]
    (fn [val]
      (reduce (fn [v op] (op v)) val ops))))

(defmulti run (fn [{cmd :cmd} _ _] cmd))

(defmethod run :mask
  [{:keys [val]} _ mem]
  (let [mask (parse-mask val)]
    [mask mem]))

(defmethod run :mem
  [{:keys [reg val]} mask mem]
  [mask (assoc mem reg (mask val))])

(defn process-command [command mask mem]
  (let [command (parse-command command)]
    (run command mask mem)))

(defn process [commands mask mem]
  (if (seq commands)
    (let [[mask' mem'] (process-command (first commands) mask mem)]
      (recur (rest commands) mask' mem'))
    mem))
