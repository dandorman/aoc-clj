(ns aoc.y2024.d23-test
  (:require [aoc.util :as u]
            [aoc.y2024.d23 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest is]]))

(def example-input (u/input 2024 23 "example"))

(def input (u/input 2024 23))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 7
                      input 926))

(deftest part-2-test
  (is (= "co,de,ka,ta" (part-2 example-input))))

(deftest ^:slow part-2-test-frd
  (is (= "az,ed,hz,it,ld,nh,pc,td,ty,ux,wc,yg,zz" (part-2 input))))
