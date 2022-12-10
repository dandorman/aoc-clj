(ns aoc.y2022.d10
  (:require
    [clojure.string :as str]
    [net.cgrand.xforms :as x]))

(defn parse-line [line]
  (if (= line "noop")
    [identity]
    (let [[_ n] (str/split line #" ")
          n (Long/parseLong n)]
      [identity (partial + n)])))

(defn parse-input [input]
  (->> input
       str/split-lines
       (mapcat parse-line)))

(defn process-commands [input]
  (->> {:x [0 1] :commands (parse-input input)}
       (iterate (fn [{[_ x] :x [command & commands] :commands :as state}]
                  (if (nil? command)
                    (assoc state :done? true)
                    (assoc state :x [x (command x)] :commands commands))))))

(defn part-1 [input]
  (->> input
       process-commands
       (transduce
         (comp
           (take-while #(not (:done? %)))
           (map-indexed (fn [i {[x _] :x}] (* i x)))
           (drop 20)
           (take-nth 40)
           (take 6))
         +)))

(defn part-2 [input]
  (let [lines (->> input
                   process-commands
                   (into
                     []
                     (comp
                       (take-while #(not (:done? %)))
                       (drop 1)
                       (x/partition 40))))]
    (doseq [line lines]
      (doseq [[idx x] (map-indexed (fn [i {[x _] :x}] [i x]) line)]
        (if (<= (dec x) idx (inc x))
          (print "█")
          (print \space)))
      (println))))

(comment
  (part-2 (u/input 2022 10 #_"example")))
